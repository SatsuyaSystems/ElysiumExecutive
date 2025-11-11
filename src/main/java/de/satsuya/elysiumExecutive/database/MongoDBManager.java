package de.satsuya.elysiumExecutive.database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import de.satsuya.elysiumExecutive.model.PunishmentLog;
import de.satsuya.elysiumExecutive.config.ConfigurationManager;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;

/**
 * Handles all MongoDB database operations asynchronously.
 * Uses MongoDB sync driver with async execution via ForkJoinPool.
 */
public class MongoDBManager {

    private final Logger logger;
    private final ConfigurationManager configManager;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> punishmentCollection;
    private static final String PUNISHMENT_COLLECTION = "punishments";

    public MongoDBManager(Logger logger, ConfigurationManager configManager) {
        this.logger = logger;
        this.configManager = configManager;
    }

    /**
     * Initialize the MongoDB connection asynchronously.
     */
    public CompletableFuture<Void> initialize() {
        return CompletableFuture.runAsync(() -> {
            try {
                String connectionString;

                // Check if URI is configured
                String uri = configManager.getDatabaseUri();
                if (uri != null && !uri.isEmpty()) {
                    connectionString = uri;
                    logger.info("Using MongoDB URI from config");
                } else {
                    // Fall back to host/port configuration
                    String host = configManager.getDatabaseHost();
                    int port = configManager.getDatabasePort();

                    if (configManager.isDatabaseAuthEnabled()) {
                        String username = configManager.getDatabaseUsername();
                        String password = configManager.getDatabasePassword();
                        String databaseName = configManager.getDatabaseName();
                        connectionString = "mongodb://" + username + ":" + password + "@" + host + ":" + port + "/" + databaseName;
                        logger.info("Using MongoDB with authentication");
                    } else {
                        connectionString = "mongodb://" + host + ":" + port;
                        logger.info("Using MongoDB without authentication");
                    }
                }

                mongoClient = MongoClients.create(connectionString);
                database = mongoClient.getDatabase(configManager.getDatabaseName());
                punishmentCollection = database.getCollection(PUNISHMENT_COLLECTION);

                logger.info("Successfully connected to MongoDB database: {}", configManager.getDatabaseName());
                createIndexes();
            } catch (Exception e) {
                logger.error("Failed to initialize MongoDB connection", e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Create necessary indexes for efficient queries.
     */
    private void createIndexes() {
        try {
            punishmentCollection.createIndex(new Document("targetPlayerUUID", 1));
            logger.debug("Index on targetPlayerUUID created");

            punishmentCollection.createIndex(new Document("punisherUUID", 1));
            logger.debug("Index on punisherUUID created");

            punishmentCollection.createIndex(new Document("createdAt", -1));
            logger.debug("Index on createdAt created");
        } catch (Exception e) {
            logger.error("Failed to create indexes", e);
        }
    }

    /**
     * Save a punishment log to the database asynchronously.
     */
    public CompletableFuture<Void> savePunishment(PunishmentLog punishment) {
        return CompletableFuture.runAsync(() -> {
            try {
                Document doc = new Document()
                        .append("targetPlayerUUID", punishment.getTargetPlayerUUID())
                        .append("targetPlayerName", punishment.getTargetPlayerName())
                        .append("punisherUUID", punishment.getPunisherUUID())
                        .append("punisherName", punishment.getPunisherName())
                        .append("type", punishment.getType().toString())
                        .append("reason", punishment.getReason())
                        .append("createdAt", java.util.Date.from(
                            punishment.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                        .append("active", punishment.isActive())
                        .append("appealed", punishment.isAppealed());

                if (punishment.getExpiresAt() != null) {
                    doc.append("expiresAt", java.util.Date.from(
                        punishment.getExpiresAt().atZone(ZoneId.systemDefault()).toInstant()));
                }

                punishmentCollection.insertOne(doc);
                logger.debug("Punishment saved to database for player: {}", punishment.getTargetPlayerName());
            } catch (Exception e) {
                logger.error("Failed to save punishment to database", e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Get all active punishments for a player.
     */
    public CompletableFuture<List<PunishmentLog>> getPlayerPunishments(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Document filter = new Document("targetPlayerUUID", playerUUID).append("active", true);
                List<PunishmentLog> punishments = new ArrayList<>();

                for (Document doc : punishmentCollection.find(filter)) {
                    punishments.add(documentToPunishment(doc));
                }

                return punishments;
            } catch (Exception e) {
                logger.error("Failed to fetch punishments for player: {}", playerUUID, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Check if a player is currently banned.
     */
    public CompletableFuture<Boolean> isPlayerBanned(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Document filter = new Document("targetPlayerUUID", playerUUID)
                        .append("active", true)
                        .append("type", new Document("$in", new ArrayList<String>() {{
                            add(PunishmentLog.PunishmentType.BAN.toString());
                            add(PunishmentLog.PunishmentType.TEMPBAN.toString());
                        }}));

                long count = punishmentCollection.countDocuments(filter);
                return count > 0;
            } catch (Exception e) {
                logger.error("Failed to check ban status for player: {}", playerUUID, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Deactivate a punishment (unban, remove warning, etc.)
     */
    public CompletableFuture<Void> deactivatePunishment(String punishmentId) {
        return CompletableFuture.runAsync(() -> {
            try {
                Document filter = new Document("_id", new ObjectId(punishmentId));
                Document update = new Document("$set", new Document("active", false));

                punishmentCollection.updateOne(filter, update);
                logger.debug("Punishment deactivated: {}", punishmentId);
            } catch (Exception e) {
                logger.error("Failed to deactivate punishment: {}", punishmentId, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Get all punishments issued by a moderator.
     */
    public CompletableFuture<List<PunishmentLog>> getModeratorPunishments(String moderatorUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Document filter = new Document("punisherUUID", moderatorUUID);
                List<PunishmentLog> punishments = new ArrayList<>();

                for (Document doc : punishmentCollection.find(filter)) {
                    punishments.add(documentToPunishment(doc));
                }

                return punishments;
            } catch (Exception e) {
                logger.error("Failed to fetch punishments for moderator: {}", moderatorUUID, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Unban a player by deactivating all active punishments for the given UUID.
     */
    public CompletableFuture<Void> unbanPlayer(String playerUUID) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Create filter to find all active punishments for this player
                Document filter = new Document("targetPlayerUUID", playerUUID).append("active", true);
                Document update = new Document("$set", new Document("active", false));

                // Update all matching documents
                var result = punishmentCollection.updateMany(filter, update);

                logger.info("Player {} unbanned - deactivated {} active punishments", playerUUID, result.getModifiedCount());
            } catch (Exception e) {
                logger.error("Failed to unban player: {}", playerUUID, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Unban a player by player name (searches targetPlayerName field).
     */
    public CompletableFuture<Void> unbanPlayerByName(String playerName) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Create filter to find all active punishments by player name
                Document filter = new Document("targetPlayerName", playerName).append("active", true);
                Document update = new Document("$set", new Document("active", false));

                // Update all matching documents
                var result = punishmentCollection.updateMany(filter, update);

                logger.info("Player {} unbanned by name - deactivated {} active punishments", playerName, result.getModifiedCount());
            } catch (Exception e) {
                logger.error("Failed to unban player by name: {}", playerName, e);
                throw new RuntimeException(e);
            }
        }, ForkJoinPool.commonPool());
    }

    /**
     * Convert a MongoDB Document to a PunishmentLog object.
     */
    private PunishmentLog documentToPunishment(Document doc) {
        PunishmentLog punishment = new PunishmentLog();
        punishment.setId(doc.getObjectId("_id").toString());
        punishment.setTargetPlayerUUID(doc.getString("targetPlayerUUID"));
        punishment.setTargetPlayerName(doc.getString("targetPlayerName"));
        punishment.setPunisherUUID(doc.getString("punisherUUID"));
        punishment.setPunisherName(doc.getString("punisherName"));
        punishment.setType(PunishmentLog.PunishmentType.valueOf(doc.getString("type")));
        punishment.setReason(doc.getString("reason"));

        Date createdDate = doc.getDate("createdAt");
        if (createdDate != null) {
            punishment.setCreatedAt(createdDate.toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime());
        }

        Date expiresDate = doc.getDate("expiresAt");
        if (expiresDate != null) {
            punishment.setExpiresAt(expiresDate.toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime());
        }

        punishment.setActive(doc.getBoolean("active", true));
        punishment.setAppealed(doc.getBoolean("appealed", false));

        return punishment;
    }

    /**
     * Close the MongoDB connection.
     */
    public void close() {
        try {
            if (mongoClient != null) {
                mongoClient.close();
                logger.info("MongoDB connection closed");
            }
        } catch (Exception e) {
            logger.error("Error closing MongoDB connection", e);
        }
    }
}


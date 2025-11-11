package de.satsuya.elysiumExecutive.service;

import de.satsuya.elysiumExecutive.database.MongoDBManager;
import de.satsuya.elysiumExecutive.model.PunishmentLog;
import de.satsuya.elysiumExecutive.config.ConfigurationManager;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling moderation operations.
 * Provides methods for banning, warning, and other punishment-related tasks.
 */
public class ModerationService {

    private final Logger logger;
    private final MongoDBManager databaseManager;
    private final ConfigurationManager configManager;

    public ModerationService(Logger logger, MongoDBManager databaseManager, ConfigurationManager configManager) {
        this.logger = logger;
        this.databaseManager = databaseManager;
        this.configManager = configManager;
    }

    /**
     * Ban a player from the network.
     */
    public CompletableFuture<Void> banPlayer(String targetUUID, String targetName,
                                             String punisherUUID, String punisherName, String reason) {
        logger.info("Banning player {} by {}: {}", targetName, punisherName, reason);

        PunishmentLog punishment = new PunishmentLog(
            targetUUID, targetName,
            punisherUUID, punisherName,
            PunishmentLog.PunishmentType.BAN, reason
        );

        return databaseManager.savePunishment(punishment);
    }

    /**
     * Temporarily ban a player for the configured duration.
     */
    public CompletableFuture<Void> tempbanPlayer(String targetUUID, String targetName,
                                                 String punisherUUID, String punisherName,
                                                 String reason) {
        logger.info("Temporarily banning player {} by {}: {}", targetName, punisherName, reason);

        int duration = configManager.getTempbanDuration();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(duration);

        PunishmentLog punishment = new PunishmentLog(
            targetUUID, targetName,
            punisherUUID, punisherName,
            PunishmentLog.PunishmentType.TEMPBAN, reason
        );
        punishment.setExpiresAt(expiresAt);

        return databaseManager.savePunishment(punishment);
    }

    /**
     * Issue a warning to a player.
     * If the player reaches max warnings, they will be automatically banned.
     */
    public CompletableFuture<Void> warnPlayer(String targetUUID, String targetName,
                                              String punisherUUID, String punisherName,
                                              String reason) {
        logger.info("Warning player {} by {}: {}", targetName, punisherName, reason);

        PunishmentLog punishment = new PunishmentLog(
            targetUUID, targetName,
            punisherUUID, punisherName,
            PunishmentLog.PunishmentType.WARNING, reason
        );

        return databaseManager.savePunishment(punishment)
            .thenCompose(v -> checkAndApplyAutoban(targetUUID, targetName, punisherUUID, punisherName));
    }

    /**
     * Unban a player from the network.
     */
    public CompletableFuture<Void> unbanPlayer(String targetUUID) {
        logger.info("Unbanning player with UUID: {}", targetUUID);

        // Simply call the database manager to deactivate all active punishments
        return databaseManager.unbanPlayer(targetUUID);
    }

    /**
     * Unban a player by name from the network.
     */
    public CompletableFuture<Void> unbanPlayerByName(String playerName) {
        logger.info("Unbanning player by name: {}", playerName);

        // Call the database manager to deactivate all active punishments by name
        return databaseManager.unbanPlayerByName(playerName);
    }

    /**
     * Remove a warning from a player.
     */
    public CompletableFuture<Void> removeWarning(String targetUUID, String warningId) {
        logger.info("Removing warning {} from player: {}", warningId, targetUUID);

        return databaseManager.deactivatePunishment(warningId);
    }

    /**
     * Check if a player is currently banned and get the punishment details.
     */
    public CompletableFuture<PunishmentLog> checkBanStatus(String targetUUID) {
        return databaseManager.getPlayerPunishments(targetUUID)
            .thenApply(punishments -> {
                for (PunishmentLog punishment : punishments) {
                    if (punishment.getType() == PunishmentLog.PunishmentType.BAN) {
                        return punishment;
                    }

                    if (punishment.getType() == PunishmentLog.PunishmentType.TEMPBAN) {
                        if (punishment.getExpiresAt() != null && LocalDateTime.now().isBefore(punishment.getExpiresAt())) {
                            return punishment;
                        }
                    }
                }
                return null;
            });
    }

    /**
     * Get active warnings count for a player.
     */
    public CompletableFuture<Integer> getWarningCount(String targetUUID) {
        return databaseManager.getPlayerPunishments(targetUUID)
            .thenApply(punishments ->
                (int) punishments.stream()
                    .filter(p -> p.getType() == PunishmentLog.PunishmentType.WARNING)
                    .count()
            );
    }

    /**
     * Check if player has reached max warnings and apply auto-ban if needed.
     */
    private CompletableFuture<Void> checkAndApplyAutoban(String targetUUID, String targetName,
                                                          String punisherUUID, String punisherName) {
        return getWarningCount(targetUUID)
            .thenCompose(warningCount -> {
                int maxWarnings = configManager.getMaxWarnings();

                if (warningCount >= maxWarnings) {
                    logger.warn("Player {} reached maximum warnings ({}), applying auto-ban",
                               targetName, maxWarnings);

                    return banPlayer(targetUUID, targetName, punisherUUID, punisherName,
                                   "Automatic ban after reaching maximum warnings (" + maxWarnings + ")");
                }

                return CompletableFuture.completedFuture(null);
            });
    }

    /**
     * Get punishment history for a player.
     */
    public CompletableFuture<List<PunishmentLog>> getPlayerHistory(String targetUUID) {
        logger.debug("Fetching punishment history for player: {}", targetUUID);

        return databaseManager.getPlayerPunishments(targetUUID);
    }

    /**
     * Get all punishments issued by a moderator.
     */
    public CompletableFuture<List<PunishmentLog>> getModeratorHistory(String moderatorUUID) {
        logger.debug("Fetching punishment history for moderator: {}", moderatorUUID);

        return databaseManager.getModeratorPunishments(moderatorUUID);
    }
}


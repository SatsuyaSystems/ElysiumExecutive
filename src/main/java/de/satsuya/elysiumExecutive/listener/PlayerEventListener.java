package de.satsuya.elysiumExecutive.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.proxy.Player;
import de.satsuya.elysiumExecutive.service.ModerationService;
import org.slf4j.Logger;

/**
 * Handles player connection events and checks for active punishments.
 */
public class PlayerEventListener {

    private final Logger logger;
    private final ModerationService moderationService;

    public PlayerEventListener(Logger logger, ModerationService moderationService) {
        this.logger = logger;
        this.moderationService = moderationService;
    }

    /**
     * Check for bans after the player logs in using PostLoginEvent.
     * This allows the connection to be fully established before checking bans.
     */
    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        String playerUUID = player.getUniqueId().toString();
        String playerName = player.getUsername();

        logger.debug("Post-login check for player: {} ({})", playerName, playerUUID);

        // Check ban status asynchronously
        moderationService.checkBanStatus(playerUUID)
            .thenAccept(punishment -> {
                if (punishment != null) {
                    logger.warn("Banned player logged in: {} - Disconnecting", playerName);

                    String messagePart1 = "§cYou are banned from this server.";
                    String messagePart2 = "";

                    if (punishment.getType().toString().equals("TEMPBAN")) {
                        messagePart1 = "§cYou are temporarily banned from this server until " +
                                   punishment.getExpiresAt() + ".";
                    }

                    if (punishment.getReason() != null && !punishment.getReason().isEmpty()) {
                        messagePart2 = "\n§cReason: " + punishment.getReason();
                    }

                    final String banMessage = messagePart1 + messagePart2;

                    // Schedule disconnect with a small delay to ensure connection is fully established
                    java.util.concurrent.CompletableFuture.delayedExecutor(100, java.util.concurrent.TimeUnit.MILLISECONDS)
                        .execute(() -> player.disconnect(net.kyori.adventure.text.Component.text(banMessage)));
                }
            })
            .exceptionally(throwable -> {
                logger.error("Error checking ban status for player: {}", playerName, throwable);
                return null;
            });
    }

    /**
     * Log player disconnect.
     */
    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        Player player = event.getPlayer();
        logger.debug("Player disconnected: {} ({})", player.getUsername(), player.getUniqueId());
    }
}






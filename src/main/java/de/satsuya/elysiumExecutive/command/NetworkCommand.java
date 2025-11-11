package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.Player;
import de.satsuya.elysiumExecutive.service.ModerationService;
import de.satsuya.elysiumExecutive.config.ConfigurationManager;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Main /network command with subcommands.
 * Handles: /network ban, /network tempban, /network warn, /network unban, /network history, /network reload
 */
public class NetworkCommand extends ModerationCommand implements SimpleCommand {

    private final ModerationService moderationService;
    private final ProxyServer proxyServer;
    private final ConfigurationManager configurationManager;

    public NetworkCommand(Logger logger, ModerationService moderationService, ProxyServer proxyServer, ConfigurationManager configurationManager) {
        super(logger);
        this.moderationService = moderationService;
        this.proxyServer = proxyServer;
        this.configurationManager = configurationManager;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        if (args.length == 0) {
            sendInfoMessage(source, "Usage: /network <ban|tempban|warn|unban|history|reload> [args]");
            return;
        }

        String subcommand = args[0].toLowerCase();
        String[] subargs = java.util.Arrays.copyOfRange(args, 1, args.length);

        switch (subcommand) {
            case "ban" -> executeBan(source, subargs);
            case "tempban" -> executeTempban(source, subargs);
            case "warn" -> executeWarn(source, subargs);
            case "unban" -> executeUnban(source, subargs);
            case "history" -> executeHistory(source, subargs);
            case "reload" -> executeReload(source);
            default -> sendErrorMessage(source, "Unknown subcommand: " + subcommand);
        }
    }

    private void executeBan(CommandSource source, String[] args) {
        if (!hasPermission(source, "elysium.moderation.ban")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        if (args.length < 2) {
            sendInfoMessage(source, "Usage: /network ban <player> <reason>");
            return;
        }

        final String targetName = args[0];
        StringBuilder reasonBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) reasonBuilder.append(" ");
            reasonBuilder.append(args[i]);
        }
        final String reason = reasonBuilder.toString();

        java.util.Optional<Player> targetOptional = proxyServer.getPlayer(targetName);
        if (targetOptional.isEmpty()) {
            sendErrorMessage(source, "Player not found: " + targetName);
            return;
        }

        Player target = targetOptional.get();
        final String punisherUUID;
        final String punisherName;

        if (source instanceof Player punisher) {
            punisherUUID = punisher.getUniqueId().toString();
            punisherName = punisher.getUsername();
        } else {
            punisherUUID = "CONSOLE";
            punisherName = "CONSOLE";
        }

        moderationService.banPlayer(target.getUniqueId().toString(), target.getUsername(),
                                   punisherUUID, punisherName, reason)
            .thenRun(() -> {
                sendSuccessMessage(source, "Player " + targetName + " has been banned.");
                logger.info("Player {} banned by {}: {}", targetName, punisherName, reason);
                target.disconnect(net.kyori.adventure.text.Component.text(
                    "§cYou have been banned from this server.\n§cReason: " + reason
                ));
            })
            .exceptionally(throwable -> {
                logger.error("Error banning player", throwable);
                sendErrorMessage(source, "An error occurred while banning the player.");
                return null;
            });
    }

    private void executeTempban(CommandSource source, String[] args) {
        if (!hasPermission(source, "elysium.moderation.ban")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        if (args.length < 2) {
            sendInfoMessage(source, "Usage: /network tempban <player> <reason>");
            return;
        }

        final String targetName = args[0];
        StringBuilder reasonBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) reasonBuilder.append(" ");
            reasonBuilder.append(args[i]);
        }
        final String reason = reasonBuilder.toString();

        java.util.Optional<Player> targetOptional = proxyServer.getPlayer(targetName);
        if (targetOptional.isEmpty()) {
            sendErrorMessage(source, "Player not found: " + targetName);
            return;
        }

        Player target = targetOptional.get();
        final String punisherUUID;
        final String punisherName;

        if (source instanceof Player punisher) {
            punisherUUID = punisher.getUniqueId().toString();
            punisherName = punisher.getUsername();
        } else {
            punisherUUID = "CONSOLE";
            punisherName = "CONSOLE";
        }

        moderationService.tempbanPlayer(target.getUniqueId().toString(), target.getUsername(),
                                       punisherUUID, punisherName, reason)
            .thenRun(() -> {
                sendSuccessMessage(source, "Player " + targetName + " has been temporarily banned.");
                logger.info("Player {} temporarily banned by {}: {}", targetName, punisherName, reason);
                target.disconnect(net.kyori.adventure.text.Component.text(
                    "§cYou have been temporarily banned from this server.\n§cReason: " + reason
                ));
            })
            .exceptionally(throwable -> {
                logger.error("Error temporarily banning player", throwable);
                sendErrorMessage(source, "An error occurred while temporarily banning the player.");
                return null;
            });
    }

    private void executeWarn(CommandSource source, String[] args) {
        if (!hasPermission(source, "elysium.moderation.warn")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        if (args.length < 2) {
            sendInfoMessage(source, "Usage: /network warn <player> <reason>");
            return;
        }

        final String targetName = args[0];
        StringBuilder reasonBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) reasonBuilder.append(" ");
            reasonBuilder.append(args[i]);
        }
        final String reason = reasonBuilder.toString();

        java.util.Optional<Player> targetOptional = proxyServer.getPlayer(targetName);
        if (targetOptional.isEmpty()) {
            sendErrorMessage(source, "Player not found: " + targetName);
            return;
        }

        Player target = targetOptional.get();
        final String punisherUUID;
        final String punisherName;

        if (source instanceof Player punisher) {
            punisherUUID = punisher.getUniqueId().toString();
            punisherName = punisher.getUsername();
        } else {
            punisherUUID = "CONSOLE";
            punisherName = "CONSOLE";
        }

        moderationService.warnPlayer(target.getUniqueId().toString(), target.getUsername(),
                                    punisherUUID, punisherName, reason)
            .thenRun(() -> {
                sendSuccessMessage(source, "Player " + targetName + " has been warned.");
                logger.info("Player {} warned by {}: {}", targetName, punisherName, reason);
                target.sendMessage(net.kyori.adventure.text.Component.text(
                    "§eYou have received a warning.\n§eReason: " + reason
                ));
            })
            .exceptionally(throwable -> {
                logger.error("Error warning player", throwable);
                sendErrorMessage(source, "An error occurred while warning the player.");
                return null;
            });
    }

    private void executeUnban(CommandSource source, String[] args) {
        if (!hasPermission(source, "elysium.moderation.unban")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        if (args.length < 1) {
            sendInfoMessage(source, "Usage: /network unban <player_name_or_uuid>");
            return;
        }

        final String targetInput = args[0];

        // Try to find player by name first (if online)
        java.util.Optional<Player> playerOptional = proxyServer.getPlayer(targetInput);

        if (playerOptional.isPresent()) {
            // Player is online, use their UUID
            final String playerUUID = playerOptional.get().getUniqueId().toString();
            final String playerName = playerOptional.get().getUsername();

            moderationService.unbanPlayer(playerUUID)
                .thenRun(() -> {
                    sendSuccessMessage(source, "Player " + playerName + " has been unbanned.");
                    logger.info("Player {} ({}) unbanned", playerName, playerUUID);
                })
                .exceptionally(throwable -> {
                    logger.error("Error unbanning player", throwable);
                    sendErrorMessage(source, "An error occurred while unbanning the player.");
                    return null;
                });
        } else {
            // Player is not online
            // First try to unban by UUID
            moderationService.unbanPlayer(targetInput)
                .thenCompose(v -> {
                    // If UUID unban worked, return completed future
                    // Otherwise try by name
                    return moderationService.unbanPlayerByName(targetInput);
                })
                .thenRun(() -> {
                    sendSuccessMessage(source, "Player " + targetInput + " has been unbanned.");
                    logger.info("Player {} unbanned", targetInput);
                })
                .exceptionally(throwable -> {
                    logger.error("Error unbanning player", throwable);
                    sendErrorMessage(source, "An error occurred while unbanning the player.");
                    return null;
                });
        }
    }

    private void executeHistory(CommandSource source, String[] args) {
        if (!hasPermission(source, "elysium.moderation.warn")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        if (args.length < 1) {
            sendInfoMessage(source, "Usage: /network history <player_uuid>");
            return;
        }

        final String playerUUID = args[0];

        moderationService.getPlayerHistory(playerUUID)
            .thenAccept(punishments -> {
                if (punishments.isEmpty()) {
                    sendInfoMessage(source, "No punishment history found for player: " + playerUUID);
                    return;
                }

                source.sendMessage(net.kyori.adventure.text.Component.text(
                    "§b╔════════════════════════════════════════╗"
                ));
                source.sendMessage(net.kyori.adventure.text.Component.text(
                    "§b║ Punishment History for: " + playerUUID
                ));
                source.sendMessage(net.kyori.adventure.text.Component.text(
                    "§b╚════════════════════════════════════════╝"
                ));

                for (de.satsuya.elysiumExecutive.model.PunishmentLog punishment : punishments) {
                    String status = punishment.isActive() ? "§aACTIVE" : "§cINACTIVE";
                    String type = punishment.getType().toString();
                    String punisher = punishment.getPunisherName();
                    String reason = punishment.getReason();

                    source.sendMessage(net.kyori.adventure.text.Component.text(
                        "§7Type: " + type + " | " + status + " | Punisher: " + punisher
                    ));
                    source.sendMessage(net.kyori.adventure.text.Component.text(
                        "§7Reason: " + reason
                    ));

                    if (punishment.getExpiresAt() != null) {
                        source.sendMessage(net.kyori.adventure.text.Component.text(
                            "§7Expires: " + punishment.getExpiresAt()
                        ));
                    }

                    source.sendMessage(net.kyori.adventure.text.Component.text(
                        "§7────────────────────────────────────────"
                    ));
                }
            })
            .exceptionally(throwable -> {
                logger.error("Error fetching history for player", throwable);
                sendErrorMessage(source, "An error occurred while fetching the history.");
                return null;
            });
    }

    private void executeReload(CommandSource source) {
        if (!hasPermission(source, "elysium.admin.reload")) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        try {
            configurationManager.reloadConfiguration();
            sendSuccessMessage(source, "Configuration reloaded successfully.");
            logger.info("Configuration reloaded");
        } catch (Exception e) {
            logger.error("Error reloading configuration", e);
            sendErrorMessage(source, "An error occurred while reloading the configuration.");
        }
    }

    @Override
    public java.util.List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();

        if (args.length == 1) {
            // Suggest subcommands
            return java.util.List.of("ban", "tempban", "warn", "unban", "history", "reload");
        } else if (args.length == 2) {
            String subcommand = args[0].toLowerCase();
            if (subcommand.equals("ban") || subcommand.equals("tempban") || subcommand.equals("warn")) {
                // Suggest online player names
                return proxyServer.getAllPlayers().stream()
                    .map(Player::getUsername)
                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
            }
        }

        return java.util.List.of();
    }
}


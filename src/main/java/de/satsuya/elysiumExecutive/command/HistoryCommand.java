package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.Player;
import de.satsuya.elysiumExecutive.service.ModerationService;
import de.satsuya.elysiumExecutive.model.PunishmentLog;
import org.slf4j.Logger;

/**
 * Command to view punishment history for a player.
 * Usage: /history <player_uuid>
 */
public class HistoryCommand extends ModerationCommand implements SimpleCommand {

    private final ModerationService moderationService;
    private final ProxyServer proxyServer;

    public HistoryCommand(Logger logger, ModerationService moderationService, ProxyServer proxyServer) {
        super(logger);
        this.moderationService = moderationService;
        this.proxyServer = proxyServer;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        // Check permission
        if (!hasPermission(source, PERMISSION_WARN)) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        // Validate arguments
        if (args.length < 1) {
            sendInfoMessage(source, "Usage: /history <player_uuid>");
            return;
        }

        final String playerUUID = args[0];

        // Fetch history asynchronously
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

                for (PunishmentLog punishment : punishments) {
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
}


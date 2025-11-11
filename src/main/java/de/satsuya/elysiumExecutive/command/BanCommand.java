package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.Player;
import de.satsuya.elysiumExecutive.service.ModerationService;
import org.slf4j.Logger;

/**
 * Command to ban a player from the network.
 * Usage: /ban <player> <reason>
 */
public class BanCommand extends ModerationCommand implements SimpleCommand {

    private final ModerationService moderationService;
    private final ProxyServer proxyServer;

    public BanCommand(Logger logger, ModerationService moderationService, ProxyServer proxyServer) {
        super(logger);
        this.moderationService = moderationService;
        this.proxyServer = proxyServer;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        // Check permission
        if (!hasPermission(source, PERMISSION_BAN)) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        // Validate arguments
        if (args.length < 2) {
            sendInfoMessage(source, "Usage: /ban <player> <reason>");
            return;
        }

        final String targetName = args[0];
        StringBuilder reasonBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) reasonBuilder.append(" ");
            reasonBuilder.append(args[i]);
        }
        final String reason = reasonBuilder.toString();

        // Find the player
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

        // Execute ban asynchronously
        moderationService.banPlayer(target.getUniqueId().toString(), target.getUsername(),
                                   punisherUUID, punisherName, reason)
            .thenRun(() -> {
                sendSuccessMessage(source, "Player " + targetName + " has been banned.");
                logger.info("Player {} banned by {}: {}", targetName, punisherName, reason);

                // Disconnect the player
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
}


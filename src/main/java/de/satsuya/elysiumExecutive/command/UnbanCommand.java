package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.CommandSource;
import de.satsuya.elysiumExecutive.service.ModerationService;
import org.slf4j.Logger;

/**
 * Command to unban a player from the network.
 * Usage: /unban <player_uuid>
 */
public class UnbanCommand extends ModerationCommand implements SimpleCommand {

    private final ModerationService moderationService;

    public UnbanCommand(Logger logger, ModerationService moderationService) {
        super(logger);
        this.moderationService = moderationService;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        // Check permission
        if (!hasPermission(source, PERMISSION_UNBAN)) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        // Validate arguments
        if (args.length < 1) {
            sendInfoMessage(source, "Usage: /unban <player_uuid>");
            return;
        }

        final String targetUUID = args[0];

        // Execute unban asynchronously
        moderationService.unbanPlayer(targetUUID)
            .thenRun(() -> {
                sendSuccessMessage(source, "Player with UUID " + targetUUID + " has been unbanned.");
                logger.info("Player {} unbanned by console", targetUUID);
            })
            .exceptionally(throwable -> {
                logger.error("Error unbanning player", throwable);
                sendErrorMessage(source, "An error occurred while unbanning the player.");
                return null;
            });
    }
}


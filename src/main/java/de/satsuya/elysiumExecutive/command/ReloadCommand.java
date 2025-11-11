package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.CommandSource;
import de.satsuya.elysiumExecutive.config.ConfigurationManager;
import org.slf4j.Logger;

/**
 * Command to reload the plugin configuration.
 * Usage: /elysium reload
 */
public class ReloadCommand extends ModerationCommand implements SimpleCommand {

    private final ConfigurationManager configurationManager;

    public ReloadCommand(Logger logger, ConfigurationManager configurationManager) {
        super(logger);
        this.configurationManager = configurationManager;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();

        // Check permission
        if (!hasPermission(source, PERMISSION_RELOAD)) {
            sendErrorMessage(source, "You do not have permission to use this command.");
            return;
        }

        try {
            configurationManager.reloadConfiguration();
            sendSuccessMessage(source, "Configuration reloaded successfully.");
            logger.info("Configuration reloaded by {}",
                       source instanceof com.velocitypowered.api.proxy.Player player ?
                       player.getUsername() : "CONSOLE");
        } catch (Exception e) {
            logger.error("Error reloading configuration", e);
            sendErrorMessage(source, "An error occurred while reloading the configuration.");
        }
    }
}


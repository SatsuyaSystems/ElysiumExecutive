package de.satsuya.elysiumExecutive;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import de.satsuya.elysiumExecutive.config.ConfigurationManager;
import de.satsuya.elysiumExecutive.database.MongoDBManager;
import de.satsuya.elysiumExecutive.service.ModerationService;
import de.satsuya.elysiumExecutive.listener.PlayerEventListener;
import de.satsuya.elysiumExecutive.command.*;

import java.nio.file.Path;

/**
 * ElysiumExecutive - Moderation Plugin for Velocity Proxy
 *
 * This plugin provides comprehensive moderation features including:
 * - Ban system with permanent and temporary bans
 * - Warning system with auto-ban after max warnings
 * - MongoDB database integration
 * - Async database operations
 * - Reloadable configuration
 */
@Plugin(id = "elysiumexecutive", name = "ElysiumExecutive", version = "1.0-SNAPSHOT")
public class ElysiumExecutive {

    @Inject
    private Logger logger;

    @Inject
    private ProxyServer proxyServer;

    @Inject
    @DataDirectory
    private Path dataDirectory;

    private ConfigurationManager configurationManager;
    private MongoDBManager databaseManager;
    private ModerationService moderationService;

    /**
     * Initialize the plugin when the proxy starts.
     */
    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("Initializing ElysiumExecutive Moderation Plugin...");

        try {
            // Initialize configuration
            configurationManager = new ConfigurationManager(logger, dataDirectory);
            logger.info("Configuration manager initialized");

            // Initialize database
            databaseManager = new MongoDBManager(logger, configurationManager);
            databaseManager.initialize().get();
            logger.info("Database manager initialized");

            // Initialize moderation service
            moderationService = new ModerationService(logger, databaseManager, configurationManager);
            logger.info("Moderation service initialized");

            // Register event listeners
            proxyServer.getEventManager().register(this, new PlayerEventListener(logger, moderationService));
            logger.info("Event listeners registered");

            // Register commands
            registerCommands();
            logger.info("Commands registered");

            logger.info("ElysiumExecutive Moderation Plugin successfully loaded!");

        } catch (Exception e) {
            logger.error("Failed to initialize ElysiumExecutive plugin", e);
        }
    }

    /**
     * Register all moderation commands under /network.
     */
    private void registerCommands() {
        com.velocitypowered.api.command.CommandManager commandManager = proxyServer.getCommandManager();

        // Ban command: /network ban
        commandManager.register("network",
            new NetworkCommand(logger, moderationService, proxyServer, configurationManager));
        logger.debug("Registered /network command with subcommands");
    }

    /**
     * Cleanup when the plugin is disabled.
     */
    public void onProxyShutdown() {
        logger.info("Shutting down ElysiumExecutive...");
        if (databaseManager != null) {
            databaseManager.close();
        }
        logger.info("ElysiumExecutive shutdown complete");
    }
}

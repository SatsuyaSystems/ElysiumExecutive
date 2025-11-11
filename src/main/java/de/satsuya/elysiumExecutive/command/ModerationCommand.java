package de.satsuya.elysiumExecutive.command;

import com.velocitypowered.api.command.CommandSource;
import org.slf4j.Logger;

/**
 * Base class for moderation commands.
 * Provides common functionality and permission checking.
 */
public abstract class ModerationCommand {

    protected final Logger logger;
    protected static final String PERMISSION_BAN = "elysium.moderation.ban";
    protected static final String PERMISSION_WARN = "elysium.moderation.warn";
    protected static final String PERMISSION_UNBAN = "elysium.moderation.unban";
    protected static final String PERMISSION_RELOAD = "elysium.admin.reload";

    public ModerationCommand(Logger logger) {
        this.logger = logger;
    }


    /**
     * Check if a command source has the required permission.
     */
    protected boolean hasPermission(CommandSource source, String permission) {
        return source.hasPermission(permission);
    }

    /**
     * Send an error message to a command source.
     */
    protected void sendErrorMessage(CommandSource source, String message) {
        source.sendMessage(net.kyori.adventure.text.Component.text(
            "§c[ElysiumExecutive] " + message
        ));
    }

    /**
     * Send a success message to a command source.
     */
    protected void sendSuccessMessage(CommandSource source, String message) {
        source.sendMessage(net.kyori.adventure.text.Component.text(
            "§a[ElysiumExecutive] " + message
        ));
    }

    /**
     * Send an info message to a command source.
     */
    protected void sendInfoMessage(CommandSource source, String message) {
        source.sendMessage(net.kyori.adventure.text.Component.text(
            "§b[ElysiumExecutive] " + message
        ));
    }
}


package de.satsuya.elysiumExecutive.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Utility class for formatting messages with colors and components.
 */
public class MessageFormatter {

    private static final String PREFIX = "§b[ElysiumExecutive]§r ";

    /**
     * Create a success message component.
     */
    public static Component success(String message) {
        return Component.text(PREFIX).append(
            Component.text(message, NamedTextColor.GREEN)
        );
    }

    /**
     * Create an error message component.
     */
    public static Component error(String message) {
        return Component.text(PREFIX).append(
            Component.text(message, NamedTextColor.RED)
        );
    }

    /**
     * Create an info message component.
     */
    public static Component info(String message) {
        return Component.text(PREFIX).append(
            Component.text(message, NamedTextColor.AQUA)
        );
    }

    /**
     * Create a warning message component.
     */
    public static Component warning(String message) {
        return Component.text(PREFIX).append(
            Component.text(message, NamedTextColor.YELLOW)
        );
    }

    /**
     * Format a ban message for a player.
     */
    public static Component formatBanMessage(String reason) {
        Component message = Component.text("§cYou have been banned from this server.", NamedTextColor.RED);

        if (reason != null && !reason.isEmpty()) {
            message = message.append(Component.newline())
                .append(Component.text("§cReason: " + reason, NamedTextColor.RED));
        }

        return message;
    }

    /**
     * Format a tempban message for a player.
     */
    public static Component formatTempbanMessage(String reason, String expiryDate) {
        Component message = Component.text("§cYou have been temporarily banned from this server.", NamedTextColor.RED);

        if (expiryDate != null && !expiryDate.isEmpty()) {
            message = message.append(Component.newline())
                .append(Component.text("§cExpires: " + expiryDate, NamedTextColor.RED));
        }

        if (reason != null && !reason.isEmpty()) {
            message = message.append(Component.newline())
                .append(Component.text("§cReason: " + reason, NamedTextColor.RED));
        }

        return message;
    }

    /**
     * Format a warning message for a player.
     */
    public static Component formatWarningMessage(String reason, int currentWarnings, int maxWarnings) {
        Component message = Component.text("§eYou have received a warning.", NamedTextColor.YELLOW);

        message = message.append(Component.newline())
            .append(Component.text(
                "§eWarnings: " + currentWarnings + "/" + maxWarnings,
                NamedTextColor.YELLOW
            ));

        if (reason != null && !reason.isEmpty()) {
            message = message.append(Component.newline())
                .append(Component.text("§eReason: " + reason, NamedTextColor.YELLOW));
        }

        return message;
    }
}


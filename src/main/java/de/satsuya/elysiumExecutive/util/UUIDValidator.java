package de.satsuya.elysiumExecutive.util;

import java.util.UUID;

/**
 * Utility class for UUID validation and conversion.
 */
public class UUIDValidator {

    /**
     * Validate if a string is a valid UUID.
     */
    public static boolean isValidUUID(String uuid) {
        try {
            UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Try to parse a UUID from a string, returning null if invalid.
     */
    public static UUID parseUUID(String uuid) {
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Remove hyphens from a UUID string.
     */
    public static String removeHyphens(String uuid) {
        return uuid.replace("-", "");
    }

    /**
     * Add hyphens to a UUID string (if not already present).
     */
    public static String addHyphens(String uuid) {
        if (uuid.contains("-")) {
            return uuid;
        }

        if (uuid.length() != 32) {
            return null;
        }

        return new StringBuilder(uuid)
            .insert(8, "-")
            .insert(13, "-")
            .insert(18, "-")
            .insert(23, "-")
            .toString();
    }
}


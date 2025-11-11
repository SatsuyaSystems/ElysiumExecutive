package de.satsuya.elysiumExecutive.config;

import org.yaml.snakeyaml.Yaml;
import org.slf4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Manages configuration loading and reloading from YAML files.
 */
public class ConfigurationManager {

    private final Logger logger;
    private final Path configPath;
    private final Yaml yaml;
    private Map<String, Object> config;

    public ConfigurationManager(Logger logger, Path pluginDataDirectory) {
        this.logger = logger;
        this.yaml = new Yaml();
        this.configPath = pluginDataDirectory.resolve("config.yml");
        this.config = new java.util.HashMap<>();

        loadConfiguration();
    }

    /**
     * Load the configuration from the YAML file.
     * If the file does not exist, it will be created with default values.
     */
    public void loadConfiguration() {
        try {
            if (!Files.exists(configPath)) {
                createDefaultConfiguration();
            }

            try (InputStream inputStream = Files.newInputStream(configPath)) {
                config = yaml.load(inputStream);
                if (config == null) {
                    config = new java.util.HashMap<>();
                }
                logger.info("Configuration loaded successfully from {}", configPath);
            }
        } catch (IOException e) {
            logger.error("Failed to load configuration", e);
        }
    }

    /**
     * Reload the configuration from disk.
     */
    public void reloadConfiguration() {
        logger.info("Reloading configuration...");
        loadConfiguration();
        logger.info("Configuration reloaded successfully");
    }

    /**
     * Create a default configuration file if it doesn't exist.
     */
    private void createDefaultConfiguration() throws IOException {
        Files.createDirectories(configPath.getParent());

        String defaultConfig = "# ElysiumExecutive Moderation Plugin Configuration\n" +
                "\n" +
                "# MongoDB Database Settings\n" +
                "database:\n" +
                "  host: localhost\n" +
                "  port: 27017\n" +
                "  database_name: elysium\n" +
                "  username: \"\"\n" +
                "  password: \"\"\n" +
                "  use_auth: false\n" +
                "\n" +
                "# Moderation Settings\n" +
                "moderation:\n" +
                "  default_ban_duration: 0\n" +
                "  tempban_duration: 7\n" +
                "  max_warnings: 3\n" +
                "  log_to_console: true\n" +
                "\n" +
                "# Messages\n" +
                "messages:\n" +
                "  ban: \"You have been banned from this network.\"\n" +
                "  tempban: \"You have been temporarily banned for {duration} days.\"\n" +
                "  warn: \"You have received a warning. {current}/{max} warnings.\"\n" +
                "  unban: \"You have been unbanned from this network.\"\n" +
                "  command_error: \"An error occurred while executing the command.\"";

        Files.writeString(configPath, defaultConfig);
        logger.info("Default configuration created at {}", configPath);
    }

    // Getter methods
    public String getDatabaseHost() {
        return getString(new Object[]{"database", "host"}, "localhost");
    }

    public int getDatabasePort() {
        return getInt(new Object[]{"database", "port"}, 27017);
    }

    public String getDatabaseName() {
        return getString(new Object[]{"database", "database_name"}, "elysium");
    }

    public String getDatabaseUsername() {
        return getString(new Object[]{"database", "username"}, "");
    }

    public String getDatabasePassword() {
        return getString(new Object[]{"database", "password"}, "");
    }

    public boolean isDatabaseAuthEnabled() {
        return getBoolean(new Object[]{"database", "use_auth"}, false);
    }

    public String getDatabaseUri() {
        return getString(new Object[]{"database", "uri"}, "");
    }

    public int getDefaultBanDuration() {
        return getInt(new Object[]{"moderation", "default_ban_duration"}, 0);
    }

    public int getTempbanDuration() {
        return getInt(new Object[]{"moderation", "tempban_duration"}, 7);
    }

    public int getMaxWarnings() {
        return getInt(new Object[]{"moderation", "max_warnings"}, 3);
    }

    public boolean isLogToConsole() {
        return getBoolean(new Object[]{"moderation", "log_to_console"}, true);
    }

    public String getMessage(String key, String defaultValue) {
        return getString(new Object[]{"messages", key}, defaultValue);
    }

    // Utility methods for nested value retrieval
    private String getString(Object[] path, String defaultValue) {
        Object value = getNestedValue(path);
        return value instanceof String ? (String) value : defaultValue;
    }

    private int getInt(Object[] path, int defaultValue) {
        Object value = getNestedValue(path);
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private boolean getBoolean(Object[] path, boolean defaultValue) {
        Object value = getNestedValue(path);
        if (value instanceof Boolean) {
            return (Boolean) value;
        } else if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return defaultValue;
    }
    // Utility methods for nested value retrieval
    @SuppressWarnings("unchecked")
    private Object getNestedValue(Object[] path) {
        Map<String, Object> current = config;
        for (int i = 0; i < path.length - 1; i++) {
            Object next = current.get(path[i]);
            if (!(next instanceof Map)) {
                return null;
            }
            current = (Map<String, Object>) next;
        }
        return current.get(path[path.length - 1]);
    }

    public Path getConfigPath() {
        return configPath;
    }
}


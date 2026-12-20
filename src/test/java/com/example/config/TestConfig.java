package com.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;

/**
 * Run settings. A -Dname=value system property wins over the value in
 * config/{env}.properties.
 */
public final class TestConfig {

    /** Loaded on first use, so a bad env value gives a clear error. */
    private static final class ConfigFile {
        static final Properties VALUES = load();
    }

    private TestConfig() {
    }

    public static Environment environment() {
        String value = System.getProperty("env", "INT").trim();
        try {
            return Environment.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown env '" + value + "'. Use INT, STAGE or PROD.", e);
        }
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.seconds")));
    }

    public static String browser() {
        return System.getProperty("browser", "chrome").trim().toLowerCase(Locale.ROOT);
    }

    public static boolean headless() {
        String value = System.getProperty("headless", "true").trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("headless must be true or false, got '" + value + "'");
        };
    }

    private static String get(String key) {
        String value = System.getProperty(key, ConfigFile.VALUES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting '" + key + "' for env " + environment());
        }
        return value.trim();
    }

    private static Properties load() {
        String path = "config/" + environment().name().toLowerCase(Locale.ROOT) + ".properties";
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Config file not found: " + path);
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }
}

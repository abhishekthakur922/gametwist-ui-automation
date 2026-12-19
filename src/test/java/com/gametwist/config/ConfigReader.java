package com.gametwist.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Reads test configuration from {@code config.properties}.
 * <p>
 * Lookup order for every key (first non-blank value wins):
 * <ol>
 *     <li>JVM system property, e.g. {@code -Dbrowser=firefox}</li>
 *     <li>Environment variable, e.g. {@code BROWSER=firefox} (dots become underscores, upper case)</li>
 *     <li>{@code config.properties} on the test classpath</li>
 * </ol>
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private ConfigReader() {
    }

    public static String get(String key) {
        String value = getOrEmpty(key);
        if (value.isEmpty()) {
            throw new IllegalStateException("Missing configuration value for key '" + key + "'");
        }
        return value;
    }

    /** Returns the configured value, or an empty string when the key is not set anywhere. */
    public static String getOrEmpty(String key) {
        String systemValue = System.getProperty(key);
        if (isSet(systemValue)) {
            return systemValue.trim();
        }
        String envValue = System.getenv(key.replace('.', '_').toUpperCase());
        if (isSet(envValue)) {
            return envValue.trim();
        }
        return PROPERTIES.getProperty(key, "").trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static Duration getSeconds(String key) {
        return Duration.ofSeconds(getInt(key));
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the test classpath");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }
    }
}

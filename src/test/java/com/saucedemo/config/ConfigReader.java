package com.saucedemo.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader.java  –  com.saucedemo.config package
 *
 * PURPOSE:
 *   This class is the single source of truth for all runtime configuration
 *   parameters.  Instead of hard-coding values like the browser URL, wait
 *   durations, or credentials directly inside test classes (which would
 *   make maintenance painful), we store them in a plain-text
 *   'config.properties' file and read them here.
 *
 *   Any test or page class that needs a config value simply calls:
 *       config.getProperty("url")
 *
 * DESIGN PATTERN:
 *   This is a classic "Configuration Reader / Properties Loader" pattern.
 *   The java.util.Properties class handles the key=value parsing for us.
 */
public class ConfigReader {

    // 'properties' is the in-memory map that holds all key=value pairs
    // loaded from config.properties at construction time.
    private Properties properties;

    /**
     * Constructor – executed once when BaseTest calls: new ConfigReader()
     *
     * It opens the file, loads every line into the 'properties' map, then
     * closes the stream automatically.  If the file cannot be found or
     * read, we throw a RuntimeException so the entire test suite fails
     * immediately with a clear error message rather than failing silently
     * with a NullPointerException later.
     */
    public ConfigReader() {
        try {
            // FileInputStream opens the file at the given relative path.
            // The path is relative to the Maven project root directory
            // (the folder that contains pom.xml).
            FileInputStream fileInputStream =
                    new FileInputStream("src/test/resources/config.properties");

            // Initialise the Properties object that will store all pairs.
            properties = new Properties();

            // load() reads the stream line-by-line and populates the map.
            properties.load(fileInputStream);

        } catch (IOException e) {
            // Fail fast: wrap and re-throw so the runner immediately shows
            // which file could not be located or parsed.
            throw new RuntimeException(
                    "FATAL: Could not read config.properties file. "
                    + "Check that src/test/resources/config.properties exists. "
                    + "Root cause: " + e.getMessage());
        }
    }

    /**
     * getProperty(String key)
     *
     * Retrieves the String value mapped to the given key.
     * Example usage:  config.getProperty("implicitWait")  → "10"
     *
     * @param key  The property name (left-hand side of the '=' in the file).
     * @return     The corresponding value string, or null if the key is absent.
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
}

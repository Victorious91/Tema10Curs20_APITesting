package com.hapifyme.api.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Citeste configurarea din src/test/resources/config.properties.
 * Orice cheie poate fi suprascrisa cu -Dcheie=valoare la rulare (ex: mvn test -Dbase.url=...).
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private ConfigManager() {
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Nu am gasit " + CONFIG_FILE + " in classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Nu am putut citi " + CONFIG_FILE, e);
        }
        return props;
    }

    public static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Lipseste cheia '" + key + "' din " + CONFIG_FILE);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static long getLong(String key) {
        return Long.parseLong(get(key));
    }

    // --- Scurtaturi folosite des ---

    public static String baseUrl() {
        return get("base.url");
    }

    public static String endpoint(String name) {
        return get("endpoint." + name);
    }
}

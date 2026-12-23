package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader:
 * 1) Loads external config.properties if exists (same folder as jar)
 * 2) Falls back to classpath config/config.properties
 * 3) Allows override via -Dproperty=value (CI/CD friendly)
 */
public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {}

    private static void loadProperties() {
        // 1️⃣ Try external config.properties beside jar
        try (InputStream external =
                     new FileInputStream("config.properties")) {

            PROPS.load(external);
            System.out.println("Loaded external config.properties");

        } catch (IOException e) {

            // 2️⃣ Fallback to resources
            try (InputStream internal =
                         ConfigReader.class.getClassLoader()
                                 .getResourceAsStream("config/config.properties")) {

                if (internal == null) {
                    throw new IllegalStateException("Missing config.properties");
                }

                PROPS.load(internal);
                System.out.println("Loaded internal config/config.properties");

            } catch (IOException ex) {
                throw new RuntimeException("Failed to load config.properties", ex);
            }
        }
    }

    public static String getString(String key) {

        // 3️⃣ Allow system property override (CI/CD support)
        String sysProp = System.getProperty(key);
        if (sysProp != null) {
            return sysProp.trim();
        }

        String val = PROPS.getProperty(key);
        if (val == null) {
            throw new IllegalArgumentException("Missing property: " + key);
        }
        return val.trim();
    }

    public static String getStringOrDefault(String key, String defaultValue) {
        try {
            return getString(key);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static int getInt(String key) {
        return Integer.parseInt(getString(key));
    }

    public static int getIntOrDefault(String key, int defaultValue) {
        try {
            return getInt(key);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(getString(key));
    }

    public static boolean getBooleanOrDefault(String key, boolean defaultValue) {
        try {
            return getBoolean(key);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}

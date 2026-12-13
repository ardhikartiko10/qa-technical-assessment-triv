package support;

import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) throw new IllegalStateException("config.properties not found");
            P.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load config.properties", e);
        }
    }
    private Config() {}
    public static String get(String key) {
        String value = P.getProperty(key);
        if (value == null || value.isBlank() || value.startsWith("TODO")) {
            throw new IllegalStateException("Set a real locator in config.properties: " + key);
        }
        return value.trim();
    }
    public static String optional(String key) {
        String value = P.getProperty(key, "").trim();
        return value.isBlank() || value.startsWith("TODO") ? null : value;
    }
}

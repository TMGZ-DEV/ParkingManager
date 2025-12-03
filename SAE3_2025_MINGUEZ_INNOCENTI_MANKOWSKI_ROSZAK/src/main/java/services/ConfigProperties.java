package services;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigProperties {

	private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ConfigProperties.class.getClassLoader().getResourceAsStream("local.properties")) {
            if (is != null) {
                PROPS.load(is);
            } else {
                System.err.println("Alerte: src/main/resources/local.properties introuvable.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de charger local.properties", e);
        }
    }

    public static String get(String key) {
        String env = System.getenv(key);
        return (env != null && !env.isBlank()) ? env : PROPS.getProperty(key);
    }
}

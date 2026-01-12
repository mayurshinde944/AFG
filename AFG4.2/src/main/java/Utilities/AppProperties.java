package Utilities;

import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.Logger;

public final class AppProperties {

    private static final Logger log = Logs.getLogger(AppProperties.class);
    private static final Properties properties = new Properties();

    static {
        try (InputStream input =
                AppProperties.class
                        .getClassLoader()
                        .getResourceAsStream("test.properties")) {

            if (input == null) {
                throw new RuntimeException("test.properties file not found in classpath");
            }

            properties.load(input);
            log.info("test.properties loaded successfully");

        } catch (Exception e) {
            log.error("Failed to load test.properties", e);
            throw new RuntimeException(e);
        }
    }

    private AppProperties() {
        // prevent instantiation
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static int getIntProperty(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }

    public static boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(properties.getProperty(key));
    }
}

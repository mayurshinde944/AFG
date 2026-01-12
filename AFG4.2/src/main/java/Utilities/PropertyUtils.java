package Utilities;
import java.io.FileInputStream;
import java.util.Properties;

public class PropertyUtils {

    private static Properties properties;

    static {
        try {
            properties = new Properties();
            FileInputStream fis = new FileInputStream("src/test/resources/test.properties");
            properties.load(fis);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load test.properties");
        }
    }

    public static boolean isEnabled(String key) {
        return Boolean.parseBoolean(properties.getProperty(key, "false"));
    }
}

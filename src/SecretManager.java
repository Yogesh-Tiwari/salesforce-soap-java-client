import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class SecretManager {
    private Properties properties = new Properties();

    public SecretManager() {
        // Use try-with-resources for automatic stream closing
        try (InputStream input = new FileInputStream("src/properties/config.properties")) {
            // Load the properties file
            properties.load(input);
        } catch (IOException ex) {
            System.err.println("Could not find or load config.properties file.");
            ex.printStackTrace();
        }
    }

    public String getSecret(String key) {
        return properties.getProperty(key);
    }
}

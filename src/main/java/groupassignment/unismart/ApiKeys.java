package groupassignment.unismart;

import java.io.InputStream;
import java.util.Properties;

public class ApiKeys {

    private static final String CONFIG_FILE = "/config.properties.example";
    
    public static final String OPENAI_API_KEY = loadApiKey();

    private static String loadApiKey() {
        // Priority 1: Environment variable (highest priority)
        String envKey = System.getenv("OPENAI_API_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return envKey.trim();
        }

        // Priority 2: Config file
        try (InputStream input = ApiKeys.class.getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                String configKey = props.getProperty("OPENAI_API_KEY");
                if (configKey != null && !configKey.trim().isEmpty() && 
                    !configKey.equals("your-api-key-here")) {
                    return configKey.trim();
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not load config.properties.example: " + e.getMessage());
        }

        // No key found
        System.err.println("⚠️ OPENAI_API_KEY not found in environment variable or config.properties.example");
        return null;
    }

    private ApiKeys() {
    }
}

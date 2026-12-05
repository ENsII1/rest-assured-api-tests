package tr.apitest.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Reads test settings from {@code config.properties}.
 * A JVM system property with the same key (e.g. {@code -Dbase.url=...}) wins over the file,
 * so the same tests can run against different environments without code changes.
 */
public final class TestConfig {

    private static final Properties PROPS = load();

    private TestConfig() {
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static long maxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }

    private static String get(String key) {
        String fromSystem = System.getProperty(key);
        // Surefire passes "${key}" literally when the property was not given on the command line
        if (fromSystem != null && !fromSystem.isBlank() && !fromSystem.startsWith("${")) {
            return fromSystem;
        }
        String fromFile = PROPS.getProperty(key);
        if (fromFile == null) {
            throw new IllegalStateException("Missing configuration key: " + key);
        }
        return fromFile.trim();
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the test classpath");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read config.properties", e);
        }
    }
}

package it.polimi.ingsw.am38.utlis;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility for loading configuration properties from a classpath resource.
 *
 * <p>This class reads a properties file from the classpath using the provided
 * resource path and exposes convenience methods to retrieve values as String,
 * int or long. On construction the properties file is loaded into a {@link Properties}
 * object; failures during loading are wrapped in a {@link RuntimeException}.</p>
 */
public class ConfigLoader {
    private final Properties properties = new Properties();

    /**
     * Loads the properties file located at the given classpath resource path.
     *
     * @param path the classpath resource path (e.g. "config.properties")
     * @throws IOException if an I/O error occurs while opening the resource stream
     *                     (the constructor wraps other exceptions into RuntimeException)
     */
    public ConfigLoader(String path) throws IOException {
        try(InputStream in = ConfigLoader.class.
                getClassLoader().
                getResourceAsStream(path)) {
            if (in == null) {
                throw new RuntimeException(path + " not found");
            }
            properties.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Loading error", e);
        }
    }

    /**
     * Returns the property value for the provided key as a String.
     *
     * @param key the property key
     * @return the property value or {@code null} if the key is not present
     */
    public String getString(String key) {
        return properties.getProperty(key);
    }

    /**
     * Returns the property value for the provided key parsed as an int.
     *
     * @param key the property key
     * @return the parsed int value
     * @throws NumberFormatException if the property is missing or not a valid integer
     */
    public int getInt(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }

    /**
     * Returns the property value for the provided key parsed as a long.
     *
     * @param key the property key
     * @return the parsed long value
     * @throws NumberFormatException if the property is missing or not a valid long
     */
    public long getLong(String key) {
        return Long.parseLong(properties.getProperty(key));
    }
}
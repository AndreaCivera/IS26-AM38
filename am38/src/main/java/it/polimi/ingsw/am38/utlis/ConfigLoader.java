package it.polimi.ingsw.am38.utlis;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility class used to load configuration properties from a classpath resource.
 *
 * <p>This class loads a properties file using the class loader and stores its values
 * in a {@link Properties} instance. It provides convenience methods to retrieve
 * configuration values as {@link String}, {@code int} or {@code long}.</p>
 *
 * <p>If the resource cannot be found or an error occurs while loading it, a
 * {@link RuntimeException} is thrown.</p>
 */
public class ConfigLoader {
    private final Properties properties = new Properties();

    /**
     * Creates a new configuration loader and loads the specified properties resource.
     *
     * <p>The {@code path} parameter must refer to a resource available on the classpath,
     * such as {@code "config.properties"}.</p>
     *
     * @param path the classpath path of the properties resource to load
     * @throws IOException declared by the constructor signature; loading errors are
     *                     wrapped in a {@link RuntimeException} by the current implementation
     * @throws RuntimeException if the resource is not found or cannot be loaded
     */
    public ConfigLoader(String path) throws IOException {
        try (InputStream in = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(path)) {
            if (in == null) {
                throw new RuntimeException(path + " not found");
            }
            properties.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Loading error", e);
        }
    }

    /**
     * Returns the property value associated with the specified key.
     *
     * @param key the property key
     * @return the property value, or {@code null} if the key is not present
     */
    public String getString(String key) {
        return properties.getProperty(key);
    }

    /**
     * Returns the property value associated with the specified key as an integer.
     *
     * @param key the property key
     * @return the parsed integer value
     * @throws NumberFormatException if the property is missing or cannot be parsed as an integer
     */
    public int getInt(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }

    /**
     * Returns the property value associated with the specified key as a long.
     *
     * @param key the property key
     * @return the parsed long value
     * @throws NumberFormatException if the property is missing or cannot be parsed as a long
     */
    public long getLong(String key) {
        return Long.parseLong(properties.getProperty(key));
    }
}
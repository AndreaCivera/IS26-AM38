package it.polimi.ingsw.am38.network;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private final Properties properties = new Properties();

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

    public String getString(String key) {
        return properties.getProperty(key);
    }

    public int getInt(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(properties.getProperty(key));
    }

    public long getLong(String key) {
        return Long.parseLong(properties.getProperty(key));
    }
}

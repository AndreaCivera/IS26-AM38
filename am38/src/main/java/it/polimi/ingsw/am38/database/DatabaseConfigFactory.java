package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;

/**
 * Factory utility for creating {@link DatabaseConfig} objects
 * from a properties file.
 * <p>
 * This class reads the database configuration parameters from a file
 * specified by its path and builds an instance of {@code DatabaseConfig}.
 * </p>
 *
 * <p>
 * The expected properties in the file are:
 * </p>
 * <ul>
 *     <li>{@code db.type}</li>
 *     <li>{@code db.host}</li>
 *     <li>{@code db.port}</li>
 *     <li>{@code db.database}</li>
 *     <li>{@code db.user}</li>
 *     <li>{@code db.password}</li>
 * </ul>
 */
public class DatabaseConfigFactory {

    /**
     * Creates a {@link DatabaseConfig} object by reading parameters
     * from a properties file.
     * <p>
     * The value of the {@code db.type} property is converted into
     * {@link DatabaseConfig.DbType} using {@code valueOf()}, after
     * being converted to uppercase.
     * </p>
     *
     * @param filePath the path of the configuration file from which
     *                 to read the database properties
     * @return an instance of {@link DatabaseConfig} initialized with
     *         the values read from the file
     * @throws IOException if an error occurs while reading the configuration file
     * @throws IllegalStateException if the required {@code db.type} property is missing
     * @throws IllegalArgumentException if the value of {@code db.type} does not match
     *                                  any valid value of {@link DatabaseConfig.DbType}
     *                                  or if the value of {@code db.port} is not a valid integer
     */
    public static DatabaseConfig fromProperties(String filePath) throws IOException {
        ConfigLoader loader = new ConfigLoader(filePath);

        String type = loader.getString("db.type");

        if (type == null) {
            throw new IllegalStateException("Missing property: db.type");
        }
        DatabaseConfig.DbType dbType = DatabaseConfig.DbType.valueOf(type.toUpperCase());

        return new DatabaseConfig(
                dbType,
                loader.getString("db.host"),
                Integer.parseInt(loader.getString("db.port")),
                loader.getString("db.database"),
                loader.getString("db.user"),
                loader.getString("db.password")
        );
    }
}
package it.polimi.ingsw.am38.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Handles the creation of database connections.
 * <p>
 * This class uses a {@link DatabaseConfig} instance to retrieve the JDBC URL,
 * username, and password required to establish a connection to the database.
 * </p>
 *
 * <p>
 * Each call to {@link #getConnection()} creates and returns a new
 * {@link Connection} using {@link DriverManager}.
 * </p>
 */
public class ConnectionDBHandler {

    /**
     * The database configuration containing connection parameters.
     */
    private final DatabaseConfig config;

    /**
     * Creates a new database connection handler using the specified configuration.
     *
     * @param config the database configuration containing JDBC URL, username,
     *               and password
     */
    public ConnectionDBHandler(DatabaseConfig config) {
        this.config = config;
    }

    /**
     * Creates and returns a new connection to the database.
     * <p>
     * The connection is established using the JDBC URL, username, and password
     * provided by the {@link DatabaseConfig} instance.
     * </p>
     *
     * <p>
     * The caller is responsible for closing the returned connection when it is
     * no longer needed.
     * </p>
     *
     * @return a new database connection
     *
     * @throws SQLException if a database access error occurs or the connection
     *                      cannot be established
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUser(),
                config.getPassword()
        );
    }
}
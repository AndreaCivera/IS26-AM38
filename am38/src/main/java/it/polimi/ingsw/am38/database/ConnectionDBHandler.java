package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.database.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDBHandler {

    private final DatabaseConfig config;

    public ConnectionDBHandler(DatabaseConfig config) {
        this.config = config;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUser(),
                config.getPassword()
        );
    }
}
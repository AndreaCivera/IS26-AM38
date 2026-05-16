package it.polimi.ingsw.am38.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDBHandler {
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getJdbcUrl(),
                DatabaseConfig.USER,
                DatabaseConfig.PASSWORD
        );
    }
}


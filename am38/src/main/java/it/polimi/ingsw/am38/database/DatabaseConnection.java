package it.polimi.ingsw.am38.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        this.connection = DriverManager.getConnection(
                DatabaseConfig.getJdbcUrl(),
                DatabaseConfig.USER,
                DatabaseConfig.PASSWORD
        );
    }


    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()
                || !instance.connection.isValid(2)) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public static synchronized void close() {
        if (instance != null) {
            try {
                instance.connection.close();
            } catch (SQLException ignored) {}
            instance = null;
        }
    }
}
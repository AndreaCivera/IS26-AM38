package it.polimi.ingsw.am38.database;

public class DatabaseConfig {

    public enum DbType { POSTGRESQL, MYSQL }
    public static final DbType DB_TYPE = DbType.MYSQL;

    public static final String HOST     = "localhost";
    public static final int    PORT     = 3306;
    public static final String DATABASE = "mesos_db";
    public static final String USER     = "root";
    public static final String PASSWORD = "CHANGE_ME";

    public static String getJdbcUrl() {
        return switch (DB_TYPE) {
            case POSTGRESQL -> String.format(
                    "jdbc:postgresql://%s:%d/%s",
                    HOST, PORT, DATABASE
            );

            case MYSQL -> String.format(
                    "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    HOST, PORT, DATABASE
            );
        };
    }

    private DatabaseConfig() {}
}
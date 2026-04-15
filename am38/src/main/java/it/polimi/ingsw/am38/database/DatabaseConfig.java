package it.polimi.ingsw.am38.database;

/**
 * Configurazione della connessione al database.
 * Modificare i valori o caricarli da un file di properties/environment.
 */
public class DatabaseConfig {

    public enum DbType { POSTGRESQL, MYSQL }
    public static final DbType DB_TYPE = DbType.MYSQL;

    public static final String HOST     = "localhost";
    public static final int    PORT     = 3306;          // 3306 per MySQL
    public static final String DATABASE = "mesos";
    public static final String USER     = "root";
    public static final String PASSWORD = "CHANGE_ME";

    public static String getJdbcUrl() {
        return switch (DB_TYPE) {
            case POSTGRESQL -> String.format(
                    "jdbc:postgresql://%s:%d/%s", HOST, PORT, DATABASE);
            case MYSQL -> String.format(
                    "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                    HOST, PORT, DATABASE);
        };
    }

    private DatabaseConfig() {}
}

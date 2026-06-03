package it.polimi.ingsw.am38.database;

public class DatabaseConfig {

    public enum DbType { POSTGRESQL, MYSQL }

    private final DbType dbType;
    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;

    public DatabaseConfig(DbType dbType, String host, int port,
                          String database, String user, String password) {
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    public DbType getDbType() { return dbType; }
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getDatabase() { return database; }
    public String getUser() { return user; }
    public String getPassword() { return password; }

    public String getJdbcUrl() {
        return switch (dbType) {
            case POSTGRESQL ->
                    "jdbc:postgresql://%s:%d/%s".formatted(host, port, database);

            case MYSQL ->
                    "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
                            .formatted(host, port, database);
        };
    }
}
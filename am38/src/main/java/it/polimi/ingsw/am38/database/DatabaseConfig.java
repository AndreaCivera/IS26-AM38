package it.polimi.ingsw.am38.database;

/**
 * Represents the configuration required to connect to a database.
 * <p>
 * This class stores all the information needed to build a JDBC connection URL,
 * such as the database type, host, port, database name, username, and password.
 * </p>
 *
 * <p>
 * Supported database types are defined by {@link DbType}. The JDBC URL is
 * generated automatically by {@link #getJdbcUrl()} according to the selected
 * database type.
 * </p>
 */
public class DatabaseConfig {

    /**
     * Represents the supported database types.
     * <p>
     * Each value corresponds to a specific JDBC URL format.
     * </p>
     */
    public enum DbType {
        /**
         * PostgreSQL database type.
         */
        POSTGRESQL,

        /**
         * MySQL database type.
         */
        MYSQL
    }

    /**
     * The type of database used by this configuration.
     */
    private final DbType dbType;

    /**
     * The hostname or IP address of the database server.
     */
    private final String host;

    /**
     * The port on which the database server is listening.
     */
    private final int port;

    /**
     * The name of the database to connect to.
     */
    private final String database;

    /**
     * The username used for database authentication.
     */
    private final String user;

    /**
     * The password used for database authentication.
     */
    private final String password;

    /**
     * Creates a new database configuration.
     *
     * @param dbType the type of database to connect to
     * @param host the hostname or IP address of the database server
     * @param port the port on which the database server is listening
     * @param database the name of the database to connect to
     * @param user the username used for authentication
     * @param password the password used for authentication
     */
    public DatabaseConfig(
            DbType dbType,
            String host,
            int port,
            String database,
            String user,
            String password
    ) {
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    /**
     * Returns the database type.
     *
     * @return the configured database type
     */
    public DbType getDbType() {
        return dbType;
    }

    /**
     * Returns the database server host.
     *
     * @return the hostname or IP address of the database server
     */
    public String getHost() {
        return host;
    }

    /**
     * Returns the database server port.
     *
     * @return the database server port
     */
    public int getPort() {
        return port;
    }

    /**
     * Returns the database name.
     *
     * @return the name of the database
     */
    public String getDatabase() {
        return database;
    }

    /**
     * Returns the database username.
     *
     * @return the username used for database authentication
     */
    public String getUser() {
        return user;
    }

    /**
     * Returns the database password.
     *
     * @return the password used for database authentication
     */
    public String getPassword() {
        return password;
    }

    /**
     * Builds and returns the JDBC URL for this database configuration.
     * <p>
     * The generated URL depends on the configured {@link DbType}:
     * </p>
     *
     * <ul>
     *     <li>{@link DbType#POSTGRESQL}: creates a PostgreSQL JDBC URL;</li>
     *     <li>{@link DbType#MYSQL}: creates a MySQL JDBC URL with SSL disabled,
     *     public key retrieval enabled, and UTC server timezone.</li>
     * </ul>
     *
     * @return the JDBC URL generated from this configuration
     */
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
package it.polimi.ingsw.am38.database;

/**
 * Manages the singleton instance of {@link ConnectionDBHandler}.
 * <p>
 * This class is responsible for lazily initializing the database connection handler
 * using the configuration loaded from the {@code config.properties} file.
 * </p>
 */
public class DBManager {

    /**
     * Singleton instance of the database connection handler.
     */
    private static ConnectionDBHandler instance;

    /**
     * Returns the singleton instance of {@link ConnectionDBHandler}.
     * <p>
     * If the instance has not been created yet, this method loads the database
     * configuration from the {@code config.properties} file, creates a new
     * {@link ConnectionDBHandler}, and stores it for future calls.
     * </p>
     *
     * @return the singleton instance of {@link ConnectionDBHandler}
     * @throws Exception if an error occurs while loading the configuration
     *                   or creating the connection handler
     */
    public static synchronized ConnectionDBHandler getInstance() throws Exception {
        if (instance == null) {
            DatabaseConfig config = DatabaseConfigFactory.fromProperties("config.properties");
            instance = new ConnectionDBHandler(config);
        }
        return instance;
    }
}
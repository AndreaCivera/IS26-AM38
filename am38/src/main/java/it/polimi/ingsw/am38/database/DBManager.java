package it.polimi.ingsw.am38.database;


public class DBManager {

    private static ConnectionDBHandler instance;

    public static synchronized ConnectionDBHandler getInstance() throws Exception {
        if (instance == null) {
            DatabaseConfig config = DatabaseConfigFactory.fromProperties("config.properties");
            instance = new ConnectionDBHandler(config);
        }
        return instance;
    }
}
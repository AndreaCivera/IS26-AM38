package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;

public class DatabaseConfigFactory {

    public static DatabaseConfig fromProperties(String filePath) throws IOException {
        ConfigLoader loader = new ConfigLoader(filePath);

        String type = loader.getString("db.type");

        if (type == null) {
            throw new IllegalStateException("Missing property: db.type");
        }
        DatabaseConfig.DbType dbType = DatabaseConfig.DbType.valueOf(type.toUpperCase());

        return new DatabaseConfig(
                dbType,
                loader.getString("db.host"),
                Integer.parseInt(loader.getString("db.port")),
                loader.getString("db.database"),
                loader.getString("db.user"),
                loader.getString("db.password")
        );
    }
}
package it.polimi.ingsw.am38.database;

/**
 * Thrown when optional leaderboard database configuration is not provided.
 */
public class DatabaseNotConfiguredException extends IllegalStateException {

    /**
     * Creates a new exception with the specified detail message.
     *
     * @param message the detail message explaining why configuration is unavailable
     */
    public DatabaseNotConfiguredException(String message) {
        super(message);
    }
}

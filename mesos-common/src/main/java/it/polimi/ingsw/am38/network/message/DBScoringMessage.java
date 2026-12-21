package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a client message requesting leaderboard scoring data from the database.
 *
 * <p>This message contains the maximum number of players or leaderboard entries
 * requested by the client. The server uses this value to retrieve the corresponding
 * scoring results from the database.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code numOfPlayer}
 * property.</p>
 */
public class DBScoringMessage extends ClientMessage {
    private final Integer numOfPlayer;

    /**
     * Creates a new database scoring request message.
     *
     * @param numOfPlayer the maximum number of leaderboard entries to retrieve
     */
    @JsonCreator
    public DBScoringMessage(
            @JsonProperty("numOfPlayer") Integer numOfPlayer
    ) {
        this.numOfPlayer = numOfPlayer;
    }

    /**
     * Returns the maximum number of leaderboard entries requested.
     *
     * @return the requested number of players or leaderboard entries
     */
    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }
}
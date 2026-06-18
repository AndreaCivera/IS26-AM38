package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.database.GameResultEntry;

import java.util.List;

/**
 * Represents a server update containing leaderboard results retrieved from the database.
 *
 * <p>This update is sent to the client in response to a database scoring request.
 * It contains a list of {@link GameResultEntry} objects representing the retrieved
 * leaderboard entries.</p>
 *
 * <p>The constructor and getter are annotated with Jackson properties so that the
 * update can be serialized and deserialized using the {@code scoringResults} JSON
 * property.</p>
 */
public class DatabaseScoringUpdate extends ServerMessage {

    private final List<GameResultEntry> scoringResults;

    /**
     * Creates a new database scoring update.
     *
     * @param scoringResults the leaderboard entries retrieved from the database
     */
    @JsonCreator
    public DatabaseScoringUpdate(
            @JsonProperty("scoringResults") List<GameResultEntry> scoringResults
    ) {
        this.scoringResults = scoringResults;
    }

    /**
     * Returns the leaderboard entries retrieved from the database.
     *
     * @return the database scoring results
     */
    @JsonProperty("scoringResults")
    public List<GameResultEntry> getScoringResults() {
        return scoringResults;
    }
}
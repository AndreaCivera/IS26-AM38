package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.database.GameResultEntry;

import java.util.List;

public class DatabaseScoringUpdate extends ServerMessage {

    private final List<GameResultEntry> scoringResults;

    @JsonCreator
    public DatabaseScoringUpdate(
            @JsonProperty("scoringResults") List<GameResultEntry> scoringResults
    ) {
        this.scoringResults = scoringResults;
    }

    @JsonProperty("scoringResults")
    public List<GameResultEntry> getScoringResults() {
        return scoringResults;
    }
}
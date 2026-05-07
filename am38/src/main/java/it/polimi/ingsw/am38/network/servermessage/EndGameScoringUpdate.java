package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

public class EndGameScoringUpdate extends ServerMessage {

    private final ScoringResultsDTO scoringResultsDTO;

    @JsonCreator
    public EndGameScoringUpdate(
            @JsonProperty("scoringResultsDTO") ScoringResultsDTO scoringResultsDTO
    ) {
        this.scoringResultsDTO = scoringResultsDTO;
    }

    public ScoringResultsDTO getScoringResultsDTO() {
        return scoringResultsDTO;
    }
}
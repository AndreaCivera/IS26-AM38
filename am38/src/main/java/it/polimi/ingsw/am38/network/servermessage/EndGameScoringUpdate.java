package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

public class EndGameScoringUpdate extends ServerMessage {
    private final ScoringResultsDTO  scoringResultsDTO;

    public EndGameScoringUpdate(ScoringResultsDTO scoringResultsDTO) {
        this.scoringResultsDTO = scoringResultsDTO;
    }

    public ScoringResultsDTO getScoringResultsDTO() {
        return scoringResultsDTO;
    }
}

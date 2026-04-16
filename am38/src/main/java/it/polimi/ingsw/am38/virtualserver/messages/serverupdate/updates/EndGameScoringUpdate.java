package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;

public class EndGameScoringUpdate extends ServerMessage {
    private final ScoringResultsDTO  scoringResultsDTO;

    public EndGameScoringUpdate(ScoringResultsDTO scoringResultsDTO, Totem receiver) {
        super(receiver);
        this.scoringResultsDTO = scoringResultsDTO;
    }

    public ScoringResultsDTO getScoringResultsDTO() {
        return scoringResultsDTO;
    }
}

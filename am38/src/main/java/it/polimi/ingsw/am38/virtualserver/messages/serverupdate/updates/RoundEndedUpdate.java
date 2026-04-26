package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public class RoundEndedUpdate extends ServerMessage {
    private final Integer roundNumber;
    private final GameStateDTO gameStateDTO;

    public RoundEndedUpdate(GameStateDTO gameStateDTO, Integer roundNumber) {
        this.roundNumber = roundNumber;
        this.gameStateDTO = gameStateDTO;
    }


    public Integer getRoundNumber() {
        return roundNumber;
    }

    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}

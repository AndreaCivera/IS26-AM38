package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;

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

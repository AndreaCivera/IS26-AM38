package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;

public class StartGameUpdate extends ServerMessage {
    private final GameStateDTO gameStateDTO;

    public StartGameUpdate(GameStateDTO gameStateDTO) {
        this.gameStateDTO = gameStateDTO;
    }

    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}

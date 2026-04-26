package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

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

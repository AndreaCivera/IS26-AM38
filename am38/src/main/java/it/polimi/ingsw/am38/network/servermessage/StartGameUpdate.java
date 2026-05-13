package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateDTO;

public class StartGameUpdate extends ServerMessage {

    private final GameStateDTO gameStateDTO;

    @JsonCreator
    public StartGameUpdate(
            @JsonProperty("gameStateDTO") GameStateDTO gameStateDTO
    ) {
        this.gameStateDTO = gameStateDTO;
    }

    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}
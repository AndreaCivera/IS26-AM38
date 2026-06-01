package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class ReconnectionAcceptedUpdate extends ServerMessage {

    private final Totem totem;
    private final GameStateDTO gameStateDTO;

    @JsonCreator
    public ReconnectionAcceptedUpdate(
            @JsonProperty("totem") Totem totem,
            @JsonProperty("gameStateDTO") GameStateDTO gameStateDTO
    ) {
        this.totem = totem;
        this.gameStateDTO = gameStateDTO;
    }

    @JsonProperty("totem")
    public Totem getTotem() {
        return totem;
    }

    @JsonProperty("gameStateDTO")
    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}
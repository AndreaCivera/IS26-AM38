package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class ReconnectMessage extends ClientMessage {

    private final String gameId;
    private final Totem totem;

    @JsonCreator
    public ReconnectMessage(
            @JsonProperty("gameId") String gameId,
            @JsonProperty("totem") Totem totem
    ) {
        this.gameId = gameId;
        this.totem = totem;
    }

    public String getGameId() {
        return gameId;
    }

    public Totem getTotem() {
        return totem;
    }
}
package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class AcceptedConnectionUpdate extends ServerMessage {
    private final Totem totem;

    @JsonCreator
    public AcceptedConnectionUpdate(
            @JsonProperty("totem") Totem totem
    ) {
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }
}
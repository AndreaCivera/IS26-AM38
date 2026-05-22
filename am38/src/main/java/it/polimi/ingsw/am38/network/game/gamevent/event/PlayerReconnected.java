package it.polimi.ingsw.am38.network.game.gamevent.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class PlayerReconnected extends GameEvent {

    private final Totem totem;

    @JsonCreator
    public PlayerReconnected(@JsonProperty("totem") Totem totem) {
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }
}
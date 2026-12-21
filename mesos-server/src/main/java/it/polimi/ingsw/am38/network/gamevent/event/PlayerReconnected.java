package it.polimi.ingsw.am38.network.gamevent.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents an event produced when a player reconnects to the game.
 *
 * <p>This event contains the {@link Totem} of the reconnecting player and is used
 * by the lobby and game event processing pipeline to notify the game controller
 * that the player has reconnected.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the event
 * to be reconstructed from a JSON payload containing the {@code totem} property.</p>
 */
public class PlayerReconnected extends GameEvent {

    private final Totem totem;

    /**
     * Creates a new player-reconnected event.
     *
     * @param totem the totem of the reconnected player
     */
    @JsonCreator
    public PlayerReconnected(@JsonProperty("totem") Totem totem) {
        this.totem = totem;
    }

    /**
     * Returns the totem of the reconnected player.
     *
     * @return the reconnected player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}
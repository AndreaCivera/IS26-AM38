package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents an event produced when a player sends a ping to the server.
 *
 * <p>This event is used by the lobby to mark the associated player session as alive.
 * It contains the {@link Totem} of the player who sent the ping.</p>
 */
public class PingEvent extends GameEvent {
    private final Totem totem;

    /**
     * Creates a new ping event for the specified player.
     *
     * @param totem the totem of the player who sent the ping
     */
    public PingEvent(Totem totem) {
        this.totem = totem;
    }

    /**
     * Returns the totem of the player who sent the ping.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}
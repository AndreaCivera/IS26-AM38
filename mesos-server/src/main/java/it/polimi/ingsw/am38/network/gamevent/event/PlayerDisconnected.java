package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents an event produced when a player disconnects from the game or lobby.
 *
 * <p>This event contains the {@link Totem} of the disconnected player and is used
 * by the lobby and game event processing pipeline to update the player session and
 * notify the game controller when required.</p>
 */
public class PlayerDisconnected extends GameEvent {
    private final Totem totem;

    /**
     * Creates a new player-disconnected event.
     *
     * @param totem the totem of the disconnected player
     */
    public PlayerDisconnected(Totem totem) {
        this.totem = totem;
    }

    /**
     * Returns the totem of the disconnected player.
     *
     * @return the disconnected player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}
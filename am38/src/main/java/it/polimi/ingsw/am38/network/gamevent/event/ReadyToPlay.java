package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents an event produced when a player declares they are ready to play.
 *
 * <p>This event contains the {@link Totem} of the player who is ready. It is used
 * by the lobby event processing pipeline to update the player's state and to start
 * the game when all required players are ready.</p>
 */
public class ReadyToPlay extends GameEvent {
    private final Totem totem;

    /**
     * Creates a new ready-to-play event.
     *
     * @param totem the totem of the player who is ready to play
     */
    public ReadyToPlay(Totem totem) {
        this.totem = totem;
    }

    /**
     * Returns the totem of the player who is ready to play.
     *
     * @return the ready player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}
package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents an event produced when a player selects a position on the bidding trail.
 *
 * <p>This event contains the {@link Totem} of the player who selected the position
 * and the numeric position chosen by that player. It is used by the game event
 * processing pipeline to forward the position choice to the game controller.</p>
 */
public class SetPosition extends GameEvent {
    private final Totem totem;
    private final Integer position;

    /**
     * Creates a new set-position event.
     *
     * @param totem the totem of the player who selected the position
     * @param position the selected position
     */
    public SetPosition(Totem totem, Integer position) {
        this.totem = totem;
        this.position = position;
    }

    /**
     * Returns the selected position.
     *
     * @return the selected position
     */
    public Integer getPosition() {
        return position;
    }

    /**
     * Returns the totem of the player who selected the position.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}
package it.polimi.ingsw.am38.model.gamestate;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a player's turn in the game order.
 * <p>
 * Each turn is associated with a {@link Totem}, identifying the player,
 * and a {@link TurnType}, identifying the kind of turn to execute.
 * </p>
 */
public class PlayerTurn {

    /**
     * The totem of the player associated with this turn.
     */
    private final Totem totem;

    /**
     * The type of this turn.
     */
    private final TurnType turnType;

    /**
     * Creates a new player turn for the specified totem and turn type.
     *
     * @param totem the totem of the player associated with this turn
     * @param turnType the type of turn
     */
    public PlayerTurn(Totem totem, TurnType turnType) {
        this.totem = totem;
        this.turnType = turnType;
    }

    /**
     * Returns the totem of the player associated with this turn.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }

    /**
     * Returns the type of this turn.
     *
     * @return the turn type
     */
    public TurnType getTurnType() {
        return turnType;
    }

    /**
     * Checks whether the specified totem matches the totem associated with this turn.
     *
     * @param totem the totem to compare
     * @return {@code true} if the given totem matches this turn's totem;
     *         {@code false} otherwise
     */
    public Boolean compareTotem(Totem totem) {
        return totem.equals(this.totem);
    }
}
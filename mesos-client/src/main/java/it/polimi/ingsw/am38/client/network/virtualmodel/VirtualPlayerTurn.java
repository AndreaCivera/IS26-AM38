package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.gamestate.TurnType;

/**
 * Represents the virtual turn information of a player.
 *
 * <p>This class stores the virtual totem of a player and the type of turn assigned
 * to that player. It is used on the client side to represent the current player
 * turn order received from the server.</p>
 */
public class VirtualPlayerTurn {
    private final VirtualTotem playerTotem;

    private final TurnType turnType;

    /**
     * Creates a new virtual player turn.
     *
     * @param playerTotem the virtual totem of the player associated with this turn
     * @param turnType the type of turn assigned to the player
     */
    public VirtualPlayerTurn(VirtualTotem playerTotem, TurnType turnType) {
        this.playerTotem = playerTotem;
        this.turnType = turnType;
    }

    /**
     * Returns the virtual totem of the player associated with this turn.
     *
     * @return the player's virtual totem
     */
    public VirtualTotem getPlayerTotem() {
        return playerTotem;
    }

    /**
     * Returns the type of turn assigned to the player.
     *
     * @return the player's turn type
     */
    public TurnType getTurnType() {
        return turnType;
    }

    /**
     * Compares this virtual player turn's totem with the specified model totem.
     *
     * @param other the model totem to compare with this player's virtual totem
     * @return {@code true} if the virtual totem represents the specified model totem,
     *         {@code false} otherwise
     */
    public boolean compareTotem(Totem other) {
        return playerTotem.compare(other);
    }
}
package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.observers.playerturn.IBiddingTrailListeningToPlayerTurn;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.util.List;

/**
 * Defines the behavior of the bidding trail.
 * <p>
 * The bidding trail is the game component where players place their {@link Totem}s
 * in order to choose a position and perform the corresponding {@link Action}.
 * Each position may provide different effects, such as gaining food points or
 * allowing the player to take cards from specific board rows.
 * </p>
 *
 * <p>
 * This interface extends {@link IBiddingTrailListeningToPlayerTurn}, meaning that
 * the bidding trail exposes the information needed by the player turn logic,
 * such as the order of placed totems and the action associated with a specific
 * totem.
 * </p>
 */
public interface IBiddingTrail extends IBiddingTrailListeningToPlayerTurn {

    /**
     * Initializes the bidding trail according to the specified game configuration.
     * <p>
     * The configuration determines how many players are in the game and therefore
     * which bidding cells must be available.
     * </p>
     *
     * @param gameConfiguration the game configuration used to initialize the bidding trail
     */
    void init(GameConfiguration gameConfiguration);

    /**
     * Places the specified totem on the bidding trail at the given position.
     * <p>
     * The implementation should verify that the selected position is valid and
     * that the corresponding cell is free before placing the totem.
     * </p>
     *
     * @param totem the totem to place on the bidding trail
     * @param position the position where the totem should be placed
     *
     * @throws RuntimeException if the position is not valid, the cell is already occupied,
     *                          or the totem has already been placed
     */
    void placeTotem(Totem totem, int position);

    /**
     * Returns the order of the totems currently placed on the bidding trail.
     * <p>
     * The returned order is typically determined by the positions occupied by
     * the totems on the trail.
     * </p>
     *
     * @return a list containing the placed totems in bidding trail order
     */
    @Override
    List<Totem> getTotemsOrder();

    /**
     * Returns the action associated with the cell occupied by the specified totem.
     *
     * @param totem the totem whose associated action must be retrieved
     * @return the action corresponding to the position occupied by the given totem
     *
     * @throws RuntimeException if the totem is not placed on the bidding trail
     */
    @Override
    Action getAction(Totem totem);

    /**
     * Handles the disconnection of a player.
     * <p>
     * If the disconnected player's totem is currently placed on the bidding trail,
     * the implementation should remove it from the trail.
     * </p>
     *
     * @param totem the totem belonging to the disconnected player
     */
    void playerDisconnected(Totem totem);
}
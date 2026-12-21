package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.Map;

/**
 * Represents the virtual game state received when a game starts.
 *
 * <p>This class contains the initial virtual bidding trail, the initial cards on
 * the board and the scoring tables associated with each player. It is used on the
 * client side to initialize the view at the beginning of a game.</p>
 */
public class StartGameVirtualGameState {

    /**
     * The initial virtual bidding trail.
     */
    private final VirtualBiddingTrail biddingTrail;

    /**
     * The initial virtual cardboard.
     */
    private final VirtualCardOnBoard cardOnBoard;

    /**
     * The scoring tables associated with each player totem.
     */
    private final Map<VirtualTotem, VirtualScoringTable> playerHands;

    /**
     * Creates a new initial virtual game state.
     *
     * @param map the map associating each virtual totem with its scoring table
     * @param biddingTrail the initial virtual bidding trail
     * @param cardOnBoard the initial virtual cardboard
     */
    public StartGameVirtualGameState(
            Map<VirtualTotem, VirtualScoringTable> map,
            VirtualBiddingTrail biddingTrail,
            VirtualCardOnBoard cardOnBoard
    ) {
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = map;
    }

    /**
     * Returns the initial virtual bidding trail.
     *
     * @return the initial virtual bidding trail
     */
    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    /**
     * Returns the initial virtual cardboard.
     *
     * @return the initial virtual cardboard
     */
    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    /**
     * Returns the player scoring tables.
     *
     * @return the map associating each virtual totem with its virtual scoring table
     */
    public Map<VirtualTotem, VirtualScoringTable> getPlayerHands() {
        return playerHands;
    }
}

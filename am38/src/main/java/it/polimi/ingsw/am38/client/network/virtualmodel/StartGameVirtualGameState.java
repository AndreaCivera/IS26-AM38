package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.Map;

/**
 * Represents the initial virtual game state used when a game starts.
 * <p>
 * This class contains the initial bidding trail, the cards currently on the
 * board, and the scoring tables associated with each player totem.
 */
public class StartGameVirtualGameState {
    /**
     * Initial virtual bidding trail.
     */
    private final VirtualBiddingTrail biddingTrail;

    /**
     * Initial virtual card board.
     */
    private final VirtualCardOnBoard cardOnBoard;

    /**
     * Map associating each virtual totem with its scoring table.
     */
    private final Map<VirtualTotem, VirtualScoringTable> playerHands;

    /**
     * Creates a new initial virtual game state.
     *
     * @param map the map associating each virtual totem with its scoring table
     * @param biddingTrail the initial virtual bidding trail
     * @param cardOnBoard the initial virtual card board
     */
    public StartGameVirtualGameState(Map<VirtualTotem, VirtualScoringTable> map, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = map;
    }

    /**
     * Returns the initial virtual bidding trail.
     *
     * @return the virtual bidding trail
     */
    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    /**
     * Returns the initial virtual card board.
     *
     * @return the virtual card board
     */
    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    /**
     * Returns the player scoring tables.
     *
     * @return the map associating virtual totems with virtual scoring tables
     */
    public Map<VirtualTotem, VirtualScoringTable> getPlayerHands() {
        return playerHands;
    }
}
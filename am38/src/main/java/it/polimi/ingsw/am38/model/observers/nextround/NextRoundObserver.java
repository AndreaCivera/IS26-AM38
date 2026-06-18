package it.polimi.ingsw.am38.model.observers.nextround;

import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;

/**
 * Handles the transition to the next round.
 * <p>
 * This observer keeps references to the board components that must be reset
 * between rounds and updates the round counter after preparing them for the
 * next round.
 * </p>
 */
public class NextRoundObserver {

    /**
     * The bidding trail component prepared between rounds.
     */
    private BiddingTrail biddingTrail;

    /**
     * The card-on-board component prepared between rounds.
     */
    private CardOnBoard cardOnBoard;

    /**
     * The current round number.
     */
    private Integer currentRound;

    /**
     * Creates a next-round observer with the round counter initialized to 0.
     */
    public NextRoundObserver() {
        this.currentRound = 0;
    }

    /**
     * Returns the current round number.
     *
     * @return the current round number
     */
    public Integer getCurrentRound() {
        return currentRound;
    }

    /**
     * Registers the card-on-board component to be prepared for the next round.
     *
     * @param cardOnBoard the card-on-board component
     */
    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Registers the bidding trail to be prepared for the next round.
     *
     * @param biddingTrail the bidding trail component
     */
    public void addBiddingTrailAsListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    /**
     * Prepares the registered board components for the next round and increments
     * the round counter.
     */
    public void applySetForNextRound() {
        biddingTrail.setForNextRound();
        cardOnBoard.setForNextRound();
        currentRound++;
    }
}
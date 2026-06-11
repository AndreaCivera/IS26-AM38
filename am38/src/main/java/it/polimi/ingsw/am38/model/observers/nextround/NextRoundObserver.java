package it.polimi.ingsw.am38.model.observers.nextround;

import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;

/**
 * Observer for round transitions.
 * <p>
 * Manages round counter and resets card on board and bidding trail for the next round.
 */
public class NextRoundObserver {
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;

    Integer currentRound;

    /**
     * Creates a new next-round observer with round counter at 0.
     */
    public NextRoundObserver() {
        this.currentRound = 0;
    }

    /**
     * Returns the current round number.
     *
     * @return the round number
     */
    public Integer getCurrentRound() {
        return currentRound;
    }

    /**
     * Registers the card on board as a listener.
     *
     * @param cardOnBoard the card on board state
     */
    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Registers the bidding trail as a listener.
     *
     * @param biddingTrail the bidding trail
     */
    public void addBiddingTrailAsListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    /**
     * Resets both bidding trail and card on board, then increments the round counter.
     */
    public void applySetForNextRound() {
        biddingTrail.setForNextRound();
        cardOnBoard.setForNextRound();
        currentRound++;
    }

}
package it.polimi.ingsw.am38.model.observers.nextround;

import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;

public class NextRoundObserver {
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;

    Integer currentRound;

    public NextRoundObserver() {
        this.currentRound = 0;
    }

    public Integer getCurrentRound() {
        return currentRound;
    }

    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    public void addBiddingTrailAsListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    public void applySetForNextRound() {
        biddingTrail.setForNextRound();
        cardOnBoard.setForNextRound();
        currentRound++;
    }
}
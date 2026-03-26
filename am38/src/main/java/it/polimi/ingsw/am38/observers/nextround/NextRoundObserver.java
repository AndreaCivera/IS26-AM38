package it.polimi.ingsw.am38.observers.nextround;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;

public class NextRoundObserver {
    INextRoundListener biddingTrail;
    INextRoundListener cardOnBoard;

    public void addListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    public void addListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    public void applySetForNextRound() {
        // TODO

        biddingTrail.setForNextRound();
        cardOnBoard.setForNextRound();
    }
}

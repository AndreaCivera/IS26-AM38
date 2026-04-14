package it.polimi.ingsw.am38.observers.nextround;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;

import java.util.List;

public class NextRoundObserver {
    INextRoundListener biddingTrail;
    INextRoundListener cardOnBoard;
    List<PlayerHand> playerHands;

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

    //TO DO: assegnazione dei cosciotti ai player

    public void applySetForNextRound() {
        biddingTrail.setForNextRound();
        cardOnBoard.setForNextRound();
        currentRound++;
    }
}

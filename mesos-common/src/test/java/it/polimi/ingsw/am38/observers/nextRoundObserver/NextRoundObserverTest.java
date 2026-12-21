package it.polimi.ingsw.am38.observers.nextRoundObserver;

import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.observers.nextround.NextRoundObserver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NextRoundObserverTest {

    // =============================
    // TEST INITIAL STATE
    // =============================

    @Test
    void constructor_shouldInitializeCurrentRoundToZero() {
        NextRoundObserver observer = new NextRoundObserver();

        assertEquals(0, observer.getCurrentRound());
    }

    // =============================
    // TEST NEXT ROUND APPLICATION
    // =============================

    @Test
    void applySetForNextRound_shouldNotifyBiddingTrailAndCardOnBoard() {
        NextRoundObserver observer = new NextRoundObserver();

        FakeBiddingTrail biddingTrail = new FakeBiddingTrail();
        FakeCardOnBoard cardOnBoard = new FakeCardOnBoard();

        observer.addBiddingTrailAsListener(biddingTrail);
        observer.addCardOnBoardAsListener(cardOnBoard);

        observer.applySetForNextRound();

        assertTrue(biddingTrail.setForNextRoundCalled);
        assertTrue(cardOnBoard.setForNextRoundCalled);
    }

    @Test
    void applySetForNextRound_shouldIncrementCurrentRound() {
        NextRoundObserver observer = new NextRoundObserver();

        observer.addBiddingTrailAsListener(new FakeBiddingTrail());
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        observer.applySetForNextRound();

        assertEquals(1, observer.getCurrentRound());
    }

    @Test
    void applySetForNextRound_calledMultipleTimes_shouldIncrementCurrentRoundEachTime() {
        NextRoundObserver observer = new NextRoundObserver();

        FakeBiddingTrail biddingTrail = new FakeBiddingTrail();
        FakeCardOnBoard cardOnBoard = new FakeCardOnBoard();

        observer.addBiddingTrailAsListener(biddingTrail);
        observer.addCardOnBoardAsListener(cardOnBoard);

        observer.applySetForNextRound();
        observer.applySetForNextRound();
        observer.applySetForNextRound();

        assertEquals(3, observer.getCurrentRound());
        assertEquals(3, biddingTrail.setForNextRoundCalls);
        assertEquals(3, cardOnBoard.setForNextRoundCalls);
    }

    // =============================
    // TEST MISSING LISTENERS
    // =============================

    @Test
    void applySetForNextRound_withoutBiddingTrail_shouldThrowNullPointerException() {
        NextRoundObserver observer = new NextRoundObserver();

        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertThrows(NullPointerException.class, observer::applySetForNextRound);
    }

    @Test
    void applySetForNextRound_withoutCardOnBoard_shouldThrowNullPointerException() {
        NextRoundObserver observer = new NextRoundObserver();

        observer.addBiddingTrailAsListener(new FakeBiddingTrail());

        assertThrows(NullPointerException.class, observer::applySetForNextRound);
    }

    // =============================
    // FAKE CLASSES
    // =============================

    private static class FakeBiddingTrail extends BiddingTrail {

        boolean setForNextRoundCalled = false;
        int setForNextRoundCalls = 0;

        @Override
        public void setForNextRound() {
            setForNextRoundCalled = true;
            setForNextRoundCalls++;
        }
    }

    private static class FakeCardOnBoard extends CardOnBoard {

        boolean setForNextRoundCalled = false;
        int setForNextRoundCalls = 0;

        @Override
        public void setForNextRound() {
            setForNextRoundCalled = true;
            setForNextRoundCalls++;
        }
    }
}
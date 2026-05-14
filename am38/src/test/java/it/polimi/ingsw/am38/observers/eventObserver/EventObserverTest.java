package it.polimi.ingsw.am38.observers.eventObserver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.utilities.CardId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

class EventObserverTest {

    // =============================
    // TEST DUPLICATE PLAYER
    // =============================

    @Test
    void addPlayerAsListener_shouldIgnoreDuplicatePlayer() {
        IVirtualView virtualView = mock(IVirtualView.class);
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));

        eventObserver.addPlayerAsListener(playerHand);
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent event = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(event))
        );

        eventObserver.applyEvent();

        assertTrue(event.applyCalled);
        assertEquals(1, event.playerHands.size());
        assertSame(playerHand, event.playerHands.get(0));

        verify(virtualView).updateEventApllied(anyList(), any(CardDTO.class));
    }

    // =============================
    // TEST BUILDING REGISTRATION
    // =============================

    @Test
    void addBuildingAsListener_shouldRegisterBuildingInCorrectBucket() {
        IVirtualView virtualView = mock(IVirtualView.class);
        EventObserver eventObserver = new EventObserver(virtualView);

        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(building);

        Hunting hunting = new Hunting(1, 2, 2, CardId.TEST_UNIT);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(hunting);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(building));
    }

    // =============================
    // TEST MULTIPLE EVENTS
    // =============================

    @Test
    void applyEvent_shouldApplyAllEventsFromCardOnBoard() {
        IVirtualView virtualView = mock(IVirtualView.class);
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent firstEvent = new SpyHuntingEvent();
        SpyHuntingEvent secondEvent = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(firstEvent, secondEvent))
        );

        eventObserver.applyEvent();

        assertTrue(firstEvent.applyCalled);
        assertTrue(secondEvent.applyCalled);

        verify(virtualView, times(2))
                .updateEventApllied(anyList(), any(CardDTO.class));
    }

    // =============================
    // FAKE + SPY CLASSES
    // =============================

    private static class FakeCardOnBoard extends CardOnBoard {
        private final List<Event> events;

        public FakeCardOnBoard(List<Event> events) {
            this.events = events;
        }

        @Override
        public List<Event> getEvents() {
            return events;
        }
    }

    private static class SpyHuntingEvent extends Hunting {

        boolean applyCalled = false;
        List<PlayerHand> playerHands;

        public SpyHuntingEvent() {
            super(1, 2, 2, CardId.TEST_UNIT);
        }

        @Override
        public void apply(List<PlayerHand> players,
                          List<BuildingOnEventEffect> buildings) {
            applyCalled = true;
            playerHands = players;
        }
    }
}
/*
class EventObserverTest {
    @Test
    void addPlayerAsListener_shouldIgnoreDuplicatePlayer(){
        EventObserver eventObserver = new EventObserver();
        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));

        eventObserver.addPlayerAsListener(playerHand);
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent event = new SpyHuntingEvent();
        eventObserver.addCardOnBoardAsListener(new FakeCardOnBoard(List.of(event)));

        eventObserver.applyEvent();

        assertTrue(event.applyCalled);
        assertEquals(1, event.playerHands.size());
        assertSame(playerHand, event.playerHands.get(0));


    }
    private static class FakeCardOnBoard extends CardOnBoard {
        private final List<Event>  events;
        public FakeCardOnBoard(List<Event> events) {
            this.events = events;
        }

        @Override
        public List<Event> getEvents() {
            return events;
        }
    }
    private static class SpyHuntingEvent extends Hunting {
        boolean applyCalled = false;
        List<PlayerHand> playerHands;

        public SpyHuntingEvent() {
            super(1,2, 2, CardId.TEST_UNIT);
        }

        @Override
        public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings){
            applyCalled = true;
            playerHands = players;
        }
    }

    @Test
    void addBuildingAsListener_shouldRegisterBuildingInCorrectBucket(){
        EventObserver eventObserver = new EventObserver();

        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(building);

        Hunting hunting = new Hunting(1, 2, 2,  CardId.TEST_UNIT);

        List<BuildingOnEventEffect> result = eventObserver.selectBuildingOnEvent(hunting);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(building));
    }

    @Test
    void applyEvent_shouldApplyAllEventsFromCardOnBoard(){
        EventObserver eventObserver = new EventObserver();

        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent firstEvent = new SpyHuntingEvent();
        SpyHuntingEvent secondEvent = new SpyHuntingEvent();
        eventObserver.addCardOnBoardAsListener(new FakeCardOnBoard(List.of(firstEvent, secondEvent)));

        eventObserver.applyEvent();

        assertTrue(firstEvent.applyCalled);
        assertTrue(secondEvent.applyCalled);

    }



}

 */
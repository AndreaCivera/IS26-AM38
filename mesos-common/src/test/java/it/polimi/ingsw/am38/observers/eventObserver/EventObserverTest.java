package it.polimi.ingsw.am38.observers.eventObserver;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.*;
import it.polimi.ingsw.am38.model.card.events.*;
import it.polimi.ingsw.am38.model.observers.event.EventObserver;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventObserverTest {

    // =============================
    // TEST DUPLICATE PLAYER
    // =============================

    @Test
    void addPlayerAsListener_shouldIgnoreDuplicatePlayer() {
        FakeVirtualView virtualView = new FakeVirtualView();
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

        assertEquals(1, virtualView.updateEventAppliedCalls);
    }

    // =============================
    // TEST BUILDING REGISTRATION
    // =============================

    @Test
    void addBuildingAsListener_shouldRegisterBuildingInCorrectBucket() {
        FakeVirtualView virtualView = new FakeVirtualView();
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

    @Test
    void addBuildingAsListener_shouldRegisterAllEventBuildingTypesInCorrectBuckets() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        BuildingOnHunting huntingBuilding = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        BuildingOnStarvation starvationBuilding = new BuildingOnStarvation(
                1,
                new PrestigePoint(0),
                BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        BuildingOnCavePainting cavePaintingBuilding = new BuildingOnCavePainting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.CAVE_PAINTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        BuildingOnShamanicRitual shamanicRitualBuilding = new BuildingOnShamanicRitual(
                1,
                new PrestigePoint(0),
                BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(huntingBuilding);
        eventObserver.addBuildingAsListener(starvationBuilding);
        eventObserver.addBuildingAsListener(cavePaintingBuilding);
        eventObserver.addBuildingAsListener(shamanicRitualBuilding);

        assertTrue(eventObserver.selectBuildingOnEvent(
                new Hunting(1, 2, 2, CardId.TEST_UNIT)
        ).contains(huntingBuilding));

        assertTrue(eventObserver.selectBuildingOnEvent(
                new Starvation(1, 2, CardId.TEST_UNIT)
        ).contains(starvationBuilding));

        assertTrue(eventObserver.selectBuildingOnEvent(
                new CavePainting(1, 1, 2, 2, 3, CardId.TEST_UNIT)
        ).contains(cavePaintingBuilding));

        assertTrue(eventObserver.selectBuildingOnEvent(
                new ShamanicRitual(1, 2, 2, CardId.TEST_UNIT)
        ).contains(shamanicRitualBuilding));
    }

    @Test
    void selectBuildingOnEvent_withoutRegisteredBuildings_shouldReturnEmptyList() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        Hunting hunting = new Hunting(1, 2, 2, CardId.TEST_UNIT);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(hunting);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =============================
    // TEST EVENT BUILDING FILTERING
    // =============================

    @Test
    void selectBuildingOnEvent_forHunting_shouldNotReturnBuildingsFromOtherEvents() {
        EventObserver eventObserver = new EventObserver(new FakeVirtualView());

        BuildingOnStarvation starvationBuilding = new BuildingOnStarvation(
                1,
                new PrestigePoint(0),
                BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(starvationBuilding);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(
                        new Hunting(1, 2, 2, CardId.TEST_UNIT)
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void selectBuildingOnEvent_forStarvation_shouldNotReturnBuildingsFromOtherEvents() {
        EventObserver eventObserver = new EventObserver(new FakeVirtualView());

        BuildingOnHunting huntingBuilding = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(huntingBuilding);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(
                        new Starvation(1, 2, CardId.TEST_UNIT)
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =============================
    // TEST EVENT APPLICATION
    // =============================

    @Test
    void applyEvent_withNoEvents_shouldDoNothing() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of())
        );

        assertDoesNotThrow(eventObserver::applyEvent);

        assertEquals(0, virtualView.updateEventAppliedCalls);
        assertNull(virtualView.lastEventEffects);
        assertNull(virtualView.lastCardDTO);
    }

    @Test
    void applyEvent_shouldApplyAllEventsFromCardOnBoard() {
        FakeVirtualView virtualView = new FakeVirtualView();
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

        assertEquals(2, virtualView.updateEventAppliedCalls);
    }

    @Test
    void applyEvent_shouldPassCorrectBuildingsToEvent() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(building);

        SpyHuntingEvent event = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(event))
        );

        eventObserver.applyEvent();

        assertNotNull(event.receivedBuildings);
        assertEquals(1, event.receivedBuildings.size());
        assertTrue(event.receivedBuildings.contains(building));
    }

    // =============================
    // TEST VIRTUAL VIEW UPDATE
    // =============================

    @Test
    void applyEvent_shouldSendAllPlayersToVirtualView() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        eventObserver.addPlayerAsListener(p1);
        eventObserver.addPlayerAsListener(p2);

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(new SpyHuntingEvent()))
        );

        eventObserver.applyEvent();

        assertEquals(1, virtualView.updateEventAppliedCalls);
        assertNotNull(virtualView.lastEventEffects);
        assertEquals(2, virtualView.lastEventEffects.size());
        assertNotNull(virtualView.lastCardDTO);
    }

    // =============================
    // TEST APPLY FINAL EVENT
    // =============================

    @Test
    void applyFinalEvent_withNoEvents_shouldDoNothing() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(), List.of())
        );

        assertDoesNotThrow(eventObserver::applyFinalEvent);

        assertEquals(0, virtualView.updateEventAppliedCalls);
        assertNull(virtualView.lastEventEffects);
        assertNull(virtualView.lastCardDTO);
    }

    @Test
    void applyFinalEvent_shouldApplyAllEventsFromCardOnBoard() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent firstEvent = new SpyHuntingEvent();
        SpyHuntingEvent secondEvent = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(), List.of(firstEvent, secondEvent))
        );

        eventObserver.applyFinalEvent();

        assertTrue(firstEvent.applyCalled);
        assertTrue(secondEvent.applyCalled);

        assertEquals(2, virtualView.updateEventAppliedCalls);
    }

    @Test
    void applyFinalEvent_shouldPassCorrectBuildingsToEvent() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(2),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(building);

        SpyHuntingEvent event = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(), List.of(event))
        );

        eventObserver.applyFinalEvent();

        assertNotNull(event.receivedBuildings);
        assertEquals(1, event.receivedBuildings.size());
        assertTrue(event.receivedBuildings.contains(building));
    }

    @Test
    void applyFinalEvent_shouldSendAllPlayersToVirtualView() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        eventObserver.addPlayerAsListener(p1);
        eventObserver.addPlayerAsListener(p2);

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(), List.of(new SpyHuntingEvent()))
        );

        eventObserver.applyFinalEvent();

        assertEquals(1, virtualView.updateEventAppliedCalls);
        assertNotNull(virtualView.lastEventEffects);
        assertEquals(2, virtualView.lastEventEffects.size());
        assertNotNull(virtualView.lastCardDTO);
    }

    @Test
    void applyFinalEvent_shouldUseGetAllEventsAndNotGetEvents() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        SpyHuntingEvent normalEvent = new SpyHuntingEvent();
        SpyHuntingEvent finalEvent = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(normalEvent), List.of(finalEvent))
        );

        eventObserver.applyFinalEvent();

        assertFalse(normalEvent.applyCalled, "applyFinalEvent should not use getEvents()");
        assertTrue(finalEvent.applyCalled, "applyFinalEvent should use getAllEvents()");
        assertEquals(1, virtualView.updateEventAppliedCalls);
    }

    @Test
    void applyFinalEvent_shouldIgnoreDuplicatePlayers() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        PlayerHand playerHand = new PlayerHand(new Totem("P1", ColorType.BLACK));

        eventObserver.addPlayerAsListener(playerHand);
        eventObserver.addPlayerAsListener(playerHand);

        SpyHuntingEvent event = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(), List.of(event))
        );

        eventObserver.applyFinalEvent();

        assertTrue(event.applyCalled);
        assertEquals(1, event.playerHands.size());
        assertSame(playerHand, event.playerHands.get(0));

        assertEquals(1, virtualView.updateEventAppliedCalls);
        assertNotNull(virtualView.lastEventEffects);
        assertEquals(1, virtualView.lastEventEffects.size());
    }

    // =============================
    // FAKE + SPY CLASSES
    // =============================

    private static class FakeCardOnBoard extends CardOnBoard {
        private final List<Event> events;
        private final List<Event> allEvents;

        public FakeCardOnBoard(List<Event> events) {
            this(events, events);
        }

        public FakeCardOnBoard(List<Event> events, List<Event> allEvents) {
            this.events = events;
            this.allEvents = allEvents;
        }

        @Override
        public List<Event> getEvents() {
            return events;
        }

        @Override
        public List<Event> getAllEvents() {
            return allEvents;
        }
    }

    private static class SpyHuntingEvent extends Hunting {

        boolean applyCalled = false;
        List<PlayerHand> playerHands;
        List<BuildingOnEventEffect> receivedBuildings;

        public SpyHuntingEvent() {
            super(1, 2, 2, CardId.TEST_UNIT);
        }

        @Override
        public void apply(List<PlayerHand> players,
                          List<BuildingOnEventEffect> buildings) {
            applyCalled = true;
            playerHands = players;
            receivedBuildings = buildings;
        }
    }

    private static class FakeVirtualView implements IVirtualView {

        int updateEventAppliedCalls = 0;
        List<EventEffect> lastEventEffects;
        CardDTO lastCardDTO;

        @Override
        public void updateEventApplied(List<EventEffect> eventEffects, CardDTO cardDTO) {
            updateEventAppliedCalls++;
            lastEventEffects = eventEffects;
            lastCardDTO = cardDTO;
        }

        @Override
        public void updateNewPlayerOrder(List<PlayerTurnDTO> playerTurnDTOList) {
            // not needed
        }

        @Override
        public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {
            // not needed
        }

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
            // not needed
        }

        @Override
        public void updateSetPosition(TotemDTO totemDTO, Integer position) {
            // not needed
        }

        @Override
        public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
            // not needed
        }

        @Override
        public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
            // not needed
        }

        @Override
        public void updateChooseCard(TotemDTO totemDTO,
                                     List<CardDTO> cardDTOList,
                                     Integer newFoodPoints,
                                     Integer newPrestigePoints) {
            // not needed
        }

        @Override
        public void updateGameException(GameException gameException) {
            // not needed
        }

        @Override
        public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
            // not needed
        }
    }

    @Test
    void addCardOnBoardAsListener_shouldReplacePreviousCardOnBoard() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        SpyHuntingEvent firstEvent = new SpyHuntingEvent();
        SpyHuntingEvent secondEvent = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(firstEvent))
        );

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(secondEvent))
        );

        eventObserver.applyEvent();

        assertFalse(firstEvent.applyCalled);
        assertTrue(secondEvent.applyCalled);
        assertEquals(1, virtualView.updateEventAppliedCalls);
    }


    @Test
    void applyEvent_withEventButNoPlayers_shouldStillApplyEventAndUpdateView() {
        FakeVirtualView virtualView = new FakeVirtualView();
        EventObserver eventObserver = new EventObserver(virtualView);

        SpyHuntingEvent event = new SpyHuntingEvent();

        eventObserver.addCardOnBoardAsListener(
                new FakeCardOnBoard(List.of(event))
        );

        eventObserver.applyEvent();

        assertTrue(event.applyCalled);
        assertNotNull(event.playerHands);
        assertTrue(event.playerHands.isEmpty());

        assertEquals(1, virtualView.updateEventAppliedCalls);
        assertNotNull(virtualView.lastEventEffects);
        assertTrue(virtualView.lastEventEffects.isEmpty());
    }

    @Test
    void selectBuildingOnEvent_forCavePainting_shouldNotReturnBuildingsFromOtherEvents() {
        EventObserver eventObserver = new EventObserver(new FakeVirtualView());

        BuildingOnHunting huntingBuilding = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(huntingBuilding);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(
                        new CavePainting(1, 1, -1, 1, 2, CardId.TEST_UNIT)
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void selectBuildingOnEvent_forShamanicRitual_shouldNotReturnBuildingsFromOtherEvents() {
        EventObserver eventObserver = new EventObserver(new FakeVirtualView());

        BuildingOnCavePainting cavePaintingBuilding = new BuildingOnCavePainting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.CAVE_PAINTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        eventObserver.addBuildingAsListener(cavePaintingBuilding);

        List<BuildingOnEventEffect> result =
                eventObserver.selectBuildingOnEvent(
                        new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT)
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}

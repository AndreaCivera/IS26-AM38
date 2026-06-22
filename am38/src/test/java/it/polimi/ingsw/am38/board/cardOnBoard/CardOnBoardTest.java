package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.CardCatalog;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardOnBoardTest {

    private CardOnBoard cardOnBoard;
    private Deck buildingDeck;
    private GameConfiguration gameConfiguration;

    @BeforeEach
    void setUp() {
        cardOnBoard = new CardOnBoard();
        gameConfiguration = new GameConfiguration(2, BigInteger.ONE, "game1", null);
    }

    private static boolean containsSameCard(List<? extends Card> cards, Card selectedCard) {
        return cards.stream().anyMatch(card -> card == selectedCard);
    }


    private static void setPrivateField(
            Object target,
            String fieldName,
            Object value
    ) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            fail("Unable to set private field: " + fieldName, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T invokePrivateMethod(
            Object target,
            String methodName,
            Class<?>[] parameterTypes,
            Object... arguments
    ) {
        try {
            Method method = target.getClass()
                    .getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return (T) method.invoke(target, arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            if (cause instanceof Error error) {
                throw error;
            }

            return fail(
                    "Private method threw an unexpected checked exception: "
                            + methodName,
                    cause
            );
        } catch (ReflectiveOperationException e) {
            return fail("Unable to invoke private method: " + methodName, e);
        }
    }

    private static void emptyDeck(Deck deck) {
        while (deck.size() > 0) {
            deck.drawCard();
        }
    }

    @Test
    void initTable() {
        cardOnBoard.init(gameConfiguration);

        assertAll(
                () -> assertEquals(3, cardOnBoard.getBottomRow().getCharacters().size()),
                () -> assertEquals(1, cardOnBoard.getUpperRow().getBuildings().size())
        );
    }

    @Test
    void refillUpperRowValid() {
        cardOnBoard.init(gameConfiguration);

        cardOnBoard.refillUpperRow();

        assertEquals(
                6,
                cardOnBoard.getUpperRow().getEvents().size()
                        + cardOnBoard.getUpperRow().getCharacters().size()
        );
    }

    @Test
    void addBuildingToUpperRow_shouldBeVisibleInShowUpperRow() {
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        Building b2 = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(4),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(6),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(b1);
        cardOnBoard.getUpperRow().addCard(b2);

        assertAll(
                () -> assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1)),
                () -> assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b2)),
                () -> assertTrue(containsSameCard(cardOnBoard.showUpperRow(), b1)),
                () -> assertTrue(containsSameCard(cardOnBoard.showUpperRow(), b2)),
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), b1)),
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), b2))
        );
    }

    @Test
    void showUpperRow() {
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(e1);
        cardOnBoard.getUpperRow().addCard(b1);

        List<Card> cards = List.of(c1, e1, b1);

        assertAll(
                () -> assertNotNull(cardOnBoard.getUpperRow()),
                () -> assertEquals(cards, cardOnBoard.showUpperRow())
        );
    }

    @Test
    void showBottomRow() {
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(c1);
        cardOnBoard.getBottomRow().addCard(e1);
        cardOnBoard.getBottomRow().addCard(b1);

        List<Card> cards = List.of(c1, e1, b1);

        assertAll(
                () -> assertNotNull(cardOnBoard.getBottomRow()),
                () -> assertEquals(cards, cardOnBoard.showBottomRow())
        );
    }

    @Test
    void init_shouldCreateRows() {
        assertAll(
                () -> assertNotNull(cardOnBoard.getUpperRow()),
                () -> assertNotNull(cardOnBoard.getBottomRow())
        );
    }

    @Test
    void setForNextRound() {
        cardOnBoard.init(gameConfiguration);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(2, 3, 1, CardId.TEST_UNIT);

        cardOnBoard.getBottomRow().addCard(c1);
        cardOnBoard.getBottomRow().addCard(e1);

        Characters c2 = new Inventor(1, Invention.BAKERY, CardId.TEST_UNIT);
        Event e2 = new ShamanicRitual(2, 10, -5, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(c2);
        cardOnBoard.getUpperRow().addCard(e2);

        cardOnBoard.setForNextRound();

        int upperSize = cardOnBoard.getUpperRow().getCharacters().size()
                + cardOnBoard.getUpperRow().getEvents().size();

        assertAll(
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), c1)),
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getEvents(), e1)),
                () -> assertTrue(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), c2)),
                () -> assertTrue(containsSameCard(cardOnBoard.getBottomRow().getEvents(), e2)),
                () -> assertTrue(upperSize > 0)
        );
    }

    @Test
    void getUpperRow() {
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(e1);
        cardOnBoard.getUpperRow().addCard(b1);

        assertAll(
                () -> assertNotNull(cardOnBoard.getUpperRow()),
                () -> assertSame(c1, cardOnBoard.getUpperRow().getCharacters().getFirst()),
                () -> assertSame(e1, cardOnBoard.getUpperRow().getEvents().getFirst()),
                () -> assertSame(b1, cardOnBoard.getUpperRow().getBuildings().getFirst())
        );
    }

    @Test
    void getBottomRow() {
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(c1);
        cardOnBoard.getBottomRow().addCard(e1);
        cardOnBoard.getBottomRow().addCard(b1);

        assertAll(
                () -> assertNotNull(cardOnBoard.getBottomRow()),
                () -> assertSame(c1, cardOnBoard.getBottomRow().getCharacters().getFirst()),
                () -> assertSame(e1, cardOnBoard.getBottomRow().getEvents().getFirst()),
                () -> assertSame(b1, cardOnBoard.getBottomRow().getBuildings().getFirst())
        );
    }

    @Test
    void getPlayDeck() {
        cardOnBoard.init(gameConfiguration);

        assertAll(
                () -> assertEquals(2, cardOnBoard.getPlayDeck().getConfig().getNumOfPlayers()),
                () -> assertEquals(1, cardOnBoard.getPlayDeck().getConfig().getEra()),
                () -> assertEquals(DeckType.PLAYDECK, cardOnBoard.getPlayDeck().getConfig().getDeckType())
        );
    }

    @Test
    void getBuildingDeck() {
        cardOnBoard.init(gameConfiguration);

        buildingDeck = cardOnBoard.getBuildingDeck();

        assertEquals(buildingDeck, cardOnBoard.getBuildingDeck());
    }

    @Test
    void getNumOfPlayers() {
        cardOnBoard.init(gameConfiguration);

        assertEquals(2, cardOnBoard.getNumOfPlayers());
    }

    @Test
    void drawSetOfCardsValid() {
        Action action = new Action(1, 2, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Characters c2 = new Artist(1, CardId.TEST_UNIT);
        Characters c3 = new Inventor(3, Invention.BAKERY, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(c2);
        cardOnBoard.getUpperRow().addCard(c3);

        Characters c4 = new Inventor(3, Invention.FISHING, CardId.TEST_UNIT);
        Characters c5 = new Hunter(2, false, CardId.TEST_UNIT);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        Building b2 = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(c4);
        cardOnBoard.getBottomRow().addCard(c5);
        cardOnBoard.getBottomRow().addCard(b1);
        cardOnBoard.getBottomRow().addCard(b2);

        List<Characters> selectedCharacters = List.of(c1, c3, c5);
        List<Building> selectedBuildings = List.of(b1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(action, selectedCharacters, selectedBuildings)
        );

        assertAll(
                () -> assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c2)),
                () -> assertTrue(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), c4)),
                () -> assertTrue(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), b2)),

                () -> assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1)),
                () -> assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c3)),
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), c5)),
                () -> assertFalse(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), b1))
        );
    }

    @Test
    void drawSetOfCardsInvalid_whenSelectedCardIsNotOnBoard() {
        Action action = new Action(1, 1, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);

        Characters c2 = new Artist(1, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c2);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );
        cardOnBoard.getBottomRow().addCard(b1);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(c1),
                        List.of(b1)
                )
        );
    }

    @Test
    void addCard() {
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.addCard(c1);
        cardOnBoard.addCard(e1);
        cardOnBoard.addCard(b1);

        assertAll(
                () -> assertEquals(1, cardOnBoard.getUpperRow().getCharacters().size()),
                () -> assertEquals(1, cardOnBoard.getUpperRow().getEvents().size()),
                () -> assertEquals(1, cardOnBoard.getUpperRow().getBuildings().size()),
                () -> assertSame(c1, cardOnBoard.getUpperRow().getCharacters().getFirst()),
                () -> assertSame(e1, cardOnBoard.getUpperRow().getEvents().getFirst()),
                () -> assertSame(b1, cardOnBoard.getUpperRow().getBuildings().getFirst())
        );
    }

    @Test
    void getEvents() {
        Event e1 = new Hunting(3, 3, 1, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(e1);

        assertAll(
                () -> assertEquals(1, cardOnBoard.getEvents().size()),
                () -> assertSame(e1, cardOnBoard.getEvents().getFirst())
        );
    }

    @Test
    void drawSetOfCards_whenOnlyEventIsPresentAndListsAreEmpty_shouldAllowPass() {
        Action action = new Action(1, 0, 1);

        Event event = new Hunting(2, 3, 1, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(event);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(action, List.of(), List.of())
        );

        assertTrue(containsSameCard(cardOnBoard.getBottomRow().getEvents(), event));
    }

    @Test
    void setForNextRound_shouldKeepBottomBuildings() {
        cardOnBoard.init(gameConfiguration);

        Building building = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(building);

        cardOnBoard.setForNextRound();

        assertTrue(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), building));
    }

    @Test
    void drawSetOfCard_shouldRemoveCards_whenSelectionIsValid() {
        CardOnBoard board = new CardOnBoard();
        board.init(gameConfiguration);

        Characters c1 = board.getUpperRow().getCharacters().get(0);
        Characters c2 = board.getUpperRow().getCharacters().get(1);

        Action action = new Action(1, 0, 2);

        int upperBefore = board.getUpperRow().getCharacters().size();

        assertDoesNotThrow(() ->
                board.drawSetOfCard(
                        action,
                        List.of(c1, c2),
                        List.of()
                )
        );

        assertEquals(upperBefore - 2, board.getUpperRow().getCharacters().size());
        assertFalse(containsSameCard(board.getUpperRow().getCharacters(), c1));
        assertFalse(containsSameCard(board.getUpperRow().getCharacters(), c2));
    }

    @Test
    void drawSetOfCard_withAvailableBuildingAndCharacter_shouldAllowPickingOnlyCharacter() {
        Action action = new Action(1, 0, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(b1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(c1),
                        List.of()
                )
        );

        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1));
    }

    @Test
    void drawSetOfCard_withOnlyBuildingsAvailable_shouldAllowPass() {
        Action action = new Action(1, 0, 1);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(b1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of()
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1));
    }

    @Test
    void drawSetOfCard_withAvailableCharacters_shouldRejectPass() {
        Action action = new Action(1, 0, 1);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c1);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of()
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
    }

    @Test
    void drawSetOfCard_withCharacterAvailable_shouldAllowBuildingSelectionInsteadOfCharacter() {
        Action action = new Action(1, 0, 1);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(b1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of(b1)
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1));
    }

    @Test
    void drawSetOfCard_withCharacterAndBuilding_shouldAllowPickingBothWhenActionHasEnoughSlots() {
        Action action = new Action(1, 0, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(b1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(c1),
                        List.of(b1)
                )
        );

        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1));
    }

    @Test
    void drawSetOfCard_shouldRejectMoreCardsThanAllowed() {
        Action action = new Action(1, 0, 1);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);

        Building b1 = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(b1);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(c1),
                        List.of(b1)
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), b1));
    }

    @Test
    void drawSetOfCard_whenActionRequiresTwoUpperAndThreeCharactersAreAvailable_shouldAllowPickingOnlyOneCharacter() {
        Action action = new Action(1, 0, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Characters c2 = new Artist(1, CardId.TEST_UNIT);
        Characters c3 = new Inventor(3, Invention.BAKERY, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(c2);
        cardOnBoard.getUpperRow().addCard(c3);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(c1),
                        List.of()
                )
        );

        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c2));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c3));
    }

    @Test
    void drawSetOfCard_whenActionRequiresTwoUpperAndThreeCharactersAreAvailable_shouldRejectZeroCards() {
        Action action = new Action(1, 0, 2);

        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Characters c2 = new Artist(1, CardId.TEST_UNIT);
        Characters c3 = new Inventor(3, Invention.BAKERY, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(c1);
        cardOnBoard.getUpperRow().addCard(c2);
        cardOnBoard.getUpperRow().addCard(c3);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of()
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c1));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c2));
        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), c3));
    }

    @Test
    void drawSetOfCard_shouldValidateUpperAndBottomRowsIndependently() {
        Action action = new Action(1, 1, 1);

        Characters upperCharacter = new Hunter(2, false, CardId.TEST_UNIT);
        Characters bottomCharacter = new Artist(1, CardId.TEST_UNIT);

        Building upperBuilding = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(25),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(10),
                CardId.TEST_UNIT
        );

        Building bottomBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(10),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(4),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(upperCharacter);
        cardOnBoard.getUpperRow().addCard(upperBuilding);

        cardOnBoard.getBottomRow().addCard(bottomCharacter);
        cardOnBoard.getBottomRow().addCard(bottomBuilding);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(upperCharacter),
                        List.of(bottomBuilding)
                )
        );

        assertFalse(containsSameCard(cardOnBoard.getUpperRow().getCharacters(), upperCharacter));
        assertFalse(containsSameCard(cardOnBoard.getBottomRow().getBuildings(), bottomBuilding));

        assertTrue(containsSameCard(cardOnBoard.getUpperRow().getBuildings(), upperBuilding));
        assertTrue(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), bottomCharacter));
    }

    @Test
    void drawSetOfCard_shouldRejectPassOnlyOnRowWhereCharactersAreAvailable() {
        Action action = new Action(1, 1, 0);

        Characters bottomCharacter = new Artist(1, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(bottomCharacter);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of()
                )
        );

        assertTrue(containsSameCard(cardOnBoard.getBottomRow().getCharacters(), bottomCharacter));
    }

    @Test
    void drawSetOfCard_shouldRejectNullSelectedCard() {
        Action action = new Action(1, 0, 1);

        List<Characters> selectedCharacters = new ArrayList<>();
        selectedCharacters.add(null);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(
                        action,
                        selectedCharacters,
                        List.of()
                )
        );
    }


    // =========================
    // TEST AGGIUNTIVI DI COPERTURA
    // =========================

    @Test
    void init_withNullConfiguration_shouldThrowNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> cardOnBoard.init(null)
        );

        assertEquals(
                "Game configuration cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void drawSetOfCard_withNullAction_shouldThrowNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> cardOnBoard.drawSetOfCard(null, List.of(), List.of())
        );

        assertEquals("Action cannot be null", exception.getMessage());
    }

    @Test
    void drawSetOfCard_withNullSelectionListsAndNoCharacters_shouldAllowPass() {
        Building upperBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Building bottomBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(upperBuilding);
        cardOnBoard.getBottomRow().addCard(bottomBuilding);

        Action action = new Action(1, 1, 1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(action, null, null)
        );

        assertAll(
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getBuildings(),
                        upperBuilding
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getBottomRow().getBuildings(),
                        bottomBuilding
                ))
        );
    }

    @Test
    void drawSetOfCard_shouldRemoveCharacterFromBottomRow() {
        Characters character = new Hunter(2, false, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(character);

        Action action = new Action(1, 1, 0);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(character),
                        List.of()
                )
        );

        assertFalse(containsSameCard(
                cardOnBoard.getBottomRow().getCharacters(),
                character
        ));
    }

    @Test
    void drawSetOfCard_shouldRemoveBuildingFromUpperRow() {
        Building building = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(building);

        Action action = new Action(1, 0, 1);

        assertDoesNotThrow(() ->
                cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        List.of(building)
                )
        );

        assertFalse(containsSameCard(
                cardOnBoard.getUpperRow().getBuildings(),
                building
        ));
    }

    @Test
    void drawSetOfCard_shouldRejectTooManyBottomCards() {
        Characters first = new Hunter(2, false, CardId.TEST_UNIT);
        Characters second = new Artist(1, CardId.TEST_UNIT);

        cardOnBoard.getBottomRow().addCard(first);
        cardOnBoard.getBottomRow().addCard(second);

        Action action = new Action(1, 1, 0);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        List.of(first, second),
                        List.of()
                )
        );

        assertAll(
                () -> assertTrue(exception.getMessage().contains(
                        "got 0 from upper row and 2 from bottom row"
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getBottomRow().getCharacters(),
                        first
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getBottomRow().getCharacters(),
                        second
                ))
        );
    }

    @Test
    void drawSetOfCard_shouldRejectTooManyUpperCards() {
        Characters first = new Hunter(2, false, CardId.TEST_UNIT);
        Characters second = new Artist(1, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(first);
        cardOnBoard.getUpperRow().addCard(second);

        Action action = new Action(1, 0, 1);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        List.of(first, second),
                        List.of()
                )
        );

        assertAll(
                () -> assertTrue(exception.getMessage().contains(
                        "got 2 from upper row and 0 from bottom row"
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getCharacters(),
                        first
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getCharacters(),
                        second
                ))
        );
    }

    @Test
    void drawSetOfCard_shouldUseIdentityInsteadOfCardData() {
        Characters cardOnBoardInstance =
                new Hunter(2, false, CardId.TEST_UNIT);

        Characters equivalentButDifferentInstance =
                new Hunter(2, false, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(cardOnBoardInstance);

        Action action = new Action(1, 0, 1);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        List.of(equivalentButDifferentInstance),
                        List.of()
                )
        );

        assertAll(
                () -> assertEquals(
                        "Selected card is not available on the board",
                        exception.getMessage()
                ),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getCharacters(),
                        cardOnBoardInstance
                ))
        );
    }

    @Test
    void drawSetOfCard_shouldRejectCardPresentInBothRows() {
        Characters sameCard = new Hunter(2, false, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(sameCard);
        cardOnBoard.getBottomRow().addCard(sameCard);

        Action action = new Action(1, 1, 1);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        List.of(sameCard),
                        List.of()
                )
        );

        assertEquals(
                "Selected card position is ambiguous",
                exception.getMessage()
        );
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void drawSetOfCard_shouldRejectEventPassedThroughRawList() {
        Event event = new Hunting(2, 3, 1, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(event);

        List<Characters> invalidCharacters = (List) List.of(event);

        Action action = new Action(1, 0, 1);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        invalidCharacters,
                        List.of()
                )
        );

        assertEquals("Events cannot be picked", exception.getMessage());
    }

    @Test
    void drawSetOfCard_shouldRejectNullBuilding() {
        List<Building> selectedBuildings = new ArrayList<>();
        selectedBuildings.add(null);

        Action action = new Action(1, 0, 1);

        NoValidActionException exception = assertThrows(
                NoValidActionException.class,
                () -> cardOnBoard.drawSetOfCard(
                        action,
                        List.of(),
                        selectedBuildings
                )
        );

        assertEquals(
                "Selected card cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void showUpperRow_shouldReturnIndependentList() {
        Characters character = new Hunter(2, false, CardId.TEST_UNIT);

        Building building = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(character);
        cardOnBoard.getUpperRow().addCard(building);

        List<Card> shownCards = cardOnBoard.showUpperRow();
        shownCards.clear();

        assertAll(
                () -> assertTrue(shownCards.isEmpty()),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getCharacters(),
                        character
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getUpperRow().getBuildings(),
                        building
                ))
        );
    }

    @Test
    void showBottomRow_shouldReturnIndependentList() {
        Characters character = new Hunter(2, false, CardId.TEST_UNIT);

        Building building = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(character);
        cardOnBoard.getBottomRow().addCard(building);

        List<Card> shownCards = cardOnBoard.showBottomRow();
        shownCards.remove(character);

        assertAll(
                () -> assertFalse(shownCards.contains(character)),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getBottomRow().getCharacters(),
                        character
                )),
                () -> assertTrue(containsSameCard(
                        cardOnBoard.getBottomRow().getBuildings(),
                        building
                ))
        );
    }

    @Test
    void getEvents_shouldReturnSameBottomRowEventList() {
        Event first = new Hunting(2, 3, 1, CardId.TEST_UNIT);
        Event second = new Hunting(3, 4, 2, CardId.TEST_UNIT);

        cardOnBoard.getBottomRow().addCard(first);
        cardOnBoard.getBottomRow().addCard(second);

        assertAll(
                () -> assertSame(
                        cardOnBoard.getBottomRow().getEvents(),
                        cardOnBoard.getEvents()
                ),
                () -> assertEquals(
                        List.of(first, second),
                        cardOnBoard.getEvents()
                )
        );
    }



    // =========================
    // TEST MIRATI SENZA MOCKITO
    // =========================

    @Test
    void drawPlayCardOrFail_whenRealDeckIsEmpty_shouldWrapNoValidEraException() {
        Deck emptyPlayDeck = new Deck(3, 2, DeckType.PLAYDECK);
        emptyDeck(emptyPlayDeck);

        setPrivateField(cardOnBoard, "playDeck", emptyPlayDeck);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> invokePrivateMethod(
                        cardOnBoard,
                        "drawPlayCardOrFail",
                        new Class<?>[]{String.class},
                        "custom error"
                )
        );

        assertAll(
                () -> assertEquals("custom error", exception.getMessage()),
                () -> assertInstanceOf(
                        NoValidEraException.class,
                        exception.getCause()
                )
        );
    }

    @Test
    void refillUpperRow_whenEraThreeDeckIsEmpty_shouldReturnNormally() {
        Deck emptyEraThreeDeck = new Deck(3, 2, DeckType.PLAYDECK);
        emptyDeck(emptyEraThreeDeck);

        setPrivateField(cardOnBoard, "playDeck", emptyEraThreeDeck);
        setPrivateField(cardOnBoard, "numOfPlayers", 2);

        assertDoesNotThrow(cardOnBoard::refillUpperRow);

        assertEquals(3, emptyEraThreeDeck.getConfig().getEra());
    }

    @Test
    void advanceEra_whenCurrentEraIsThree_shouldReturnFalse() {
        Deck eraThreePlayDeck = new Deck(3, 2, DeckType.PLAYDECK);

        setPrivateField(cardOnBoard, "playDeck", eraThreePlayDeck);

        boolean advanced = invokePrivateMethod(
                cardOnBoard,
                "advanceEra",
                new Class<?>[0]
        );

        assertAll(
                () -> assertFalse(advanced),
                () -> assertEquals(
                        3,
                        eraThreePlayDeck.getConfig().getEra()
                )
        );
    }

    @Test
    void advanceEra_fromEraOne_shouldMoveUpperBuildingsToBottom() {
        Deck playDeck = new Deck(1, 2, DeckType.PLAYDECK);
        Deck buildingDeck = new Deck(1, 2, DeckType.BUILDINGDECK);

        // Evita che refillBuildingsUpperRow aggiunga carte non pertinenti.
        emptyDeck(buildingDeck);

        Building upperBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(upperBuilding);

        setPrivateField(cardOnBoard, "playDeck", playDeck);
        setPrivateField(cardOnBoard, "buildingDeck", buildingDeck);

        boolean advanced = invokePrivateMethod(
                cardOnBoard,
                "advanceEra",
                new Class<?>[0]
        );

        assertAll(
                () -> assertTrue(advanced),
                () -> assertEquals(2, playDeck.getConfig().getEra()),
                () -> assertEquals(2, buildingDeck.getConfig().getEra()),
                () -> assertFalse(
                        containsSameCard(
                                cardOnBoard.getUpperRow().getBuildings(),
                                upperBuilding
                        )
                ),
                () -> assertTrue(
                        containsSameCard(
                                cardOnBoard.getBottomRow().getBuildings(),
                                upperBuilding
                        )
                )
        );
    }

    @Test
    void advanceEra_enteringEraThree_shouldDiscardOldBottomBuildings() {
        Deck playDeck = new Deck(2, 2, DeckType.PLAYDECK);
        Deck buildingDeck = new Deck(2, 2, DeckType.BUILDINGDECK);

        emptyDeck(buildingDeck);

        Building oldBottomBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Building upperBuilding = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(7),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(4),
                CardId.TEST_UNIT
        );

        cardOnBoard.getBottomRow().addCard(oldBottomBuilding);
        cardOnBoard.getUpperRow().addCard(upperBuilding);

        setPrivateField(cardOnBoard, "playDeck", playDeck);
        setPrivateField(cardOnBoard, "buildingDeck", buildingDeck);

        boolean advanced = invokePrivateMethod(
                cardOnBoard,
                "advanceEra",
                new Class<?>[0]
        );

        assertAll(
                () -> assertTrue(advanced),
                () -> assertEquals(3, playDeck.getConfig().getEra()),
                () -> assertEquals(3, buildingDeck.getConfig().getEra()),

                // Il vecchio edificio della bottom viene eliminato.
                () -> assertFalse(
                        containsSameCard(
                                cardOnBoard.getBottomRow().getBuildings(),
                                oldBottomBuilding
                        )
                ),

                // L'edificio della upper dell'era 2 viene spostato nella bottom.
                () -> assertTrue(
                        containsSameCard(
                                cardOnBoard.getBottomRow().getBuildings(),
                                upperBuilding
                        )
                ),

                // La upper viene riempita con gli edifici dell'era 3.
                () -> assertFalse(
                        cardOnBoard.getUpperRow().getBuildings().isEmpty()
                ),

                // L'edificio precedente non deve restare nella upper.
                () -> assertFalse(
                        containsSameCard(
                                cardOnBoard.getUpperRow().getBuildings(),
                                upperBuilding
                        )
                )
        );
    }

    @Test
    void discardBottomBuildings_shouldClearOnlyBuildings() {
        Building bottomBuilding = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Characters bottomCharacter =
                new Hunter(2, false, CardId.TEST_UNIT);

        cardOnBoard.getBottomRow().addCard(bottomBuilding);
        cardOnBoard.getBottomRow().addCard(bottomCharacter);

        invokePrivateMethod(
                cardOnBoard,
                "discardBottomBuildings",
                new Class<?>[0]
        );

        assertAll(
                () -> assertTrue(
                        cardOnBoard.getBottomRow().getBuildings().isEmpty()
                ),
                () -> assertTrue(
                        containsSameCard(
                                cardOnBoard.getBottomRow().getCharacters(),
                                bottomCharacter
                        )
                )
        );
    }

    @Test
    void moveBuildingsUpperToBottom_shouldMoveAllBuildings() {
        Building first = new BuildingOnEndGameEffect(
                2,
                new PrestigePoint(5),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Building second = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(8),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(5),
                CardId.TEST_UNIT
        );

        cardOnBoard.getUpperRow().addCard(first);
        cardOnBoard.getUpperRow().addCard(second);

        invokePrivateMethod(
                cardOnBoard,
                "moveBuildingsUpperToBottom",
                new Class<?>[0]
        );

        assertAll(
                () -> assertTrue(
                        cardOnBoard.getUpperRow().getBuildings().isEmpty()
                ),
                () -> assertEquals(
                        List.of(first, second),
                        cardOnBoard.getBottomRow().getBuildings()
                )
        );
    }

    @Test
    void moveTribeCardsUpperToBottom_shouldPutStarvationLast() {
        Event starvation = (Event) CardCatalog.get(
                CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1
        );

        Event normalEvent = (Event) CardCatalog.get(
                CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1
        );

        Characters character =
                new Hunter(2, false, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(starvation);
        cardOnBoard.getUpperRow().addCard(normalEvent);
        cardOnBoard.getUpperRow().addCard(character);

        invokePrivateMethod(
                cardOnBoard,
                "moveTribeCardsUpperToBottom",
                new Class<?>[0]
        );

        assertAll(
                () -> assertEquals(
                        List.of(normalEvent, starvation),
                        cardOnBoard.getBottomRow().getEvents()
                ),
                () -> assertEquals(
                        List.of(character),
                        cardOnBoard.getBottomRow().getCharacters()
                ),
                () -> assertTrue(
                        cardOnBoard.getUpperRow().getEvents().isEmpty()
                ),
                () -> assertTrue(
                        cardOnBoard.getUpperRow().getCharacters().isEmpty()
                )
        );
    }

    @Test
    void moveTribeCardsUpperToBottom_withNullCardId_shouldTreatEventAsNormal() {
        Event nullIdEvent = new Hunting(2, 3, 1, null);

        Event starvation = (Event) CardCatalog.get(
                CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1
        );

        cardOnBoard.getUpperRow().addCard(starvation);
        cardOnBoard.getUpperRow().addCard(nullIdEvent);

        invokePrivateMethod(
                cardOnBoard,
                "moveTribeCardsUpperToBottom",
                new Class<?>[0]
        );

        assertEquals(
                List.of(nullIdEvent, starvation),
                cardOnBoard.getBottomRow().getEvents()
        );
    }

    @Test
    void getAllEvents_shouldReturnNormalEventsBeforeStarvationEvents() {
        Event starvation = (Event) CardCatalog.get(
                CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1
        );

        Event normalEvent = (Event) CardCatalog.get(
                CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1
        );

        cardOnBoard.getUpperRow().addCard(starvation);
        cardOnBoard.getUpperRow().addCard(normalEvent);

        assertEquals(
                List.of(normalEvent, starvation),
                cardOnBoard.getAllEvents()
        );
    }

    @Test
    void getAllEvents_withNullCardId_shouldTreatEventAsNormal() {
        Event nullIdEvent = new Hunting(2, 3, 1, null);

        Event starvation = (Event) CardCatalog.get(
                CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1
        );

        cardOnBoard.getUpperRow().addCard(starvation);
        cardOnBoard.getUpperRow().addCard(nullIdEvent);

        assertEquals(
                List.of(nullIdEvent, starvation),
                cardOnBoard.getAllEvents()
        );
    }

}

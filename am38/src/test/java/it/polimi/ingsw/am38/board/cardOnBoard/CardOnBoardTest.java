package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.Card;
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
}
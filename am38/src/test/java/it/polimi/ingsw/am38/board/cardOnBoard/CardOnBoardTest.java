package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.board.cardOnBoard.BottomRow;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.cardOnBoard.UpperRow;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardOnBoardTest {

    CardOnBoard cardOnBoard;
    UpperRow cardFromUpperRow;
    BottomRow cardFromBottomRow;
    Deck buildingDeck;
    GameConfiguration gameConfiguration;

    @BeforeEach
    void setUp() {

        cardOnBoard = new CardOnBoard();
        cardFromUpperRow = new UpperRow();
        cardFromBottomRow = new BottomRow();

        gameConfiguration = new GameConfiguration(2, BigInteger.ONE,"game1", null);
        //cardOnBoard.init(gameConfiguration);

    }

    @Test
    void initTable(){

        cardOnBoard.init(gameConfiguration);

        assertAll(
                () -> assertEquals(3, cardOnBoard.getBottomRow().getCharacters().size()),
                //refillUpperRow already tested
                () -> assertEquals(1, cardOnBoard.getUpperRow().getBuildings().size())
        );


    }

    @Test
    void refillUpperRowValid(){

        cardOnBoard.init(gameConfiguration);
        //cardOnBoard.moveUpperToBottomRow();   it's private
        cardOnBoard.refillUpperRow();

        assertEquals(6, cardOnBoard.getUpperRow().getEvents().size() +
                                        cardOnBoard.getUpperRow().getCharacters().size());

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
                () -> assertTrue(cardOnBoard.getUpperRow().getBuildings().contains(b1)),
                () -> assertTrue(cardOnBoard.getUpperRow().getBuildings().contains(b2)),
                () -> assertTrue(cardOnBoard.showUpperRow().contains(b1)),
                () -> assertTrue(cardOnBoard.showUpperRow().contains(b2)),
                () -> assertFalse(cardOnBoard.getBottomRow().getBuildings().contains(b1)),
                () -> assertFalse(cardOnBoard.getBottomRow().getBuildings().contains(b2))
        );
    }

    //get of all upper cards
    @Test
    void showUpperRow(){

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c1);

        Event e1 = new Hunting(3,3,1,CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(e1);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(b1);

        List<Card> cards = List.of(c1,e1,b1);

        assertAll(

                () -> assertNotNull(cardOnBoard.getUpperRow()),

                () -> assertEquals(cards, cardOnBoard.showUpperRow())

        );

    }

    //get of all bottom cards
    @Test
    void showBottomRow(){

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(c1);

        Event e1 = new Hunting(3,3,1, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(e1);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(b1);

        List<Card> cards = List.of(c1,e1,b1);

        assertAll(

                () -> assertNotNull(cardOnBoard.getBottomRow()),

                () -> assertEquals(cards, cardOnBoard.showBottomRow())

        );

    }

    @Test
    void init(){
        assertAll(
                () -> assertNotNull(cardOnBoard.getUpperRow()),
                () -> assertNotNull(cardOnBoard.getBottomRow())
                //initTable already tested
        );

    }

    @Test
    void setForNextRound(){

        cardOnBoard.init(gameConfiguration);

        //BottomRow
        Characters c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Event e1 = new Hunting(2, 3, 1, CardId.TEST_UNIT);

        cardOnBoard.getBottomRow().addCard(c1);
        cardOnBoard.getBottomRow().addCard(e1);

        //UpperRow
        Characters c2 = new Inventor(1, Invention.BAKERY, CardId.TEST_UNIT);
        Event e2 = new ShamanicRitual(2, 10, -5, CardId.TEST_UNIT);

        cardOnBoard.getUpperRow().addCard(c2);
        cardOnBoard.getUpperRow().addCard(e2);


        cardOnBoard.setForNextRound();

        int upperSize = cardOnBoard.getUpperRow().getCharacters().size()
                + cardOnBoard.getUpperRow().getEvents().size();

        assertAll(
                // remove bottom cards
                () -> assertFalse(cardOnBoard.getBottomRow().getCharacters().contains(c1)),
                () -> assertFalse(cardOnBoard.getBottomRow().getEvents().contains(e1)),

                // upper moved to bottom
                () -> assertTrue(cardOnBoard.getBottomRow().getCharacters().contains(c2)),
                () -> assertTrue(cardOnBoard.getBottomRow().getEvents().contains(e2)),

                // refill upper -> not empty
                () -> assertTrue(upperSize > 0)
        );



    }

    @Test
    void getUpperRow(){

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c1);

        Event e1 = new Hunting(3,3,1, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(e1);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(b1);


        assertAll(

                () -> assertNotNull(cardOnBoard.getUpperRow()),

                () -> assertEquals(c1, cardOnBoard.getUpperRow().getCharacters().getFirst()),
                () -> assertEquals(e1, cardOnBoard.getUpperRow().getEvents().getFirst()),
                () -> assertEquals(b1, cardOnBoard.getUpperRow().getBuildings().getFirst())

        );

    }

    @Test
    void getBottomRow(){

        Characters c1 = new Hunter(2,false,CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(c1);

        Event e1 = new Hunting(3,3,1,CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(e1);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(b1);


        assertAll(

                () -> assertNotNull(cardOnBoard.getBottomRow()),

                () -> assertEquals(c1, cardOnBoard.getBottomRow().getCharacters().getFirst()),
                () -> assertEquals(e1, cardOnBoard.getBottomRow().getEvents().getFirst()),
                () -> assertEquals(b1, cardOnBoard.getBottomRow().getBuildings().getFirst())

        );

    }

    @Test
    void getPlayDeck(){

        cardOnBoard.init(gameConfiguration);

        assertAll(

                () -> assertEquals(2, cardOnBoard.getPlayDeck().getConfig().getNumOfPlayers()),
                () -> assertEquals(1, cardOnBoard.getPlayDeck().getConfig().getEra()),
                () -> assertEquals(DeckType.PLAYDECK, cardOnBoard.getPlayDeck().getConfig().getDeckType())


        );
    }

    @Test
    void getBuildingDeck(){

        cardOnBoard.init(gameConfiguration);
        buildingDeck = cardOnBoard.getBuildingDeck();
        assertEquals( buildingDeck,  cardOnBoard.getBuildingDeck() );

    }

    @Test
    void getNumOfPlayers(){
        cardOnBoard.init(gameConfiguration);
        assertEquals(2,cardOnBoard.getNumOfPlayers());
    }

    @Test
    void drawSetOfCardsValid(){

        Action action = new Action(1,2,2);

        Characters c1 = new Hunter(2,false,CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c1);

        Characters c2 = new Artist(1, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c2);

        Characters c3 = new Inventor(3,Invention.BAKERY, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c3);

        Characters c4 = new Inventor(3,Invention.FISHING, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(c4);

        Characters c5 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(c5);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(b1);

        Building b2 = new BuildingOnEndGameEffect(2,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(b2);


        List<Characters> selChar = List.of(c1,c3,c5);
        List<Building> selBuil = List.of(b1);

        cardOnBoard.drawSetOfCard(action,selChar,selBuil);

        assertAll(
                () -> assertEquals(c2, cardOnBoard.getUpperRow().getCharacters().getFirst()),
                () -> assertEquals(c4, cardOnBoard.getBottomRow().getCharacters().getFirst()),
                () -> assertEquals(b2, cardOnBoard.getBottomRow().getBuildings().getFirst())
        );


    }

    @Test
    void drawSetOfCardsInvalid(){

        Action action = new Action(1,1,2);

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);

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

        List<Characters> selChar = List.of(c1);
        List<Building> selBuil = List.of(b1);

        assertThrows(NoValidActionException.class, () ->
                cardOnBoard.drawSetOfCard(action, selChar, selBuil)
        );
    }

    @Test
    void addCard(){

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.addCard(c1);

        Event e1 = new Hunting(3,3,1,CardId.TEST_UNIT);
        cardOnBoard.addCard(e1);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10),CardId.TEST_UNIT);
        cardOnBoard.addCard(b1);

        assertAll(

                () -> assertEquals(1, cardOnBoard.getUpperRow().getCharacters().size()),
                () -> assertEquals(1, cardOnBoard.getUpperRow().getEvents().size()),
                () -> assertEquals(1, cardOnBoard.getUpperRow().getBuildings().size()),

                () -> assertEquals(c1, cardOnBoard.getUpperRow().getCharacters().getFirst()),
                () -> assertEquals(e1, cardOnBoard.getUpperRow().getEvents().getFirst()),
                () -> assertEquals(b1, cardOnBoard.getUpperRow().getBuildings().getFirst())

        );

    }


    @Test
    void getEvents(){

        Event e1 = new Hunting(3,3,1,CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(e1);

        assertAll(
                () -> assertEquals(1, cardOnBoard.getEvents().size()),
                () -> assertEquals(e1, cardOnBoard.getEvents().getFirst())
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

        assertTrue(cardOnBoard.getBottomRow().getEvents().contains(event));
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

        assertTrue(cardOnBoard.getBottomRow().getBuildings().contains(building));
    }

    @Test
    void drawSetOfCard_shouldThrow_whenNotEnoughCardsAndListsAreNotEmpty() throws Exception {
        CardOnBoard board = new CardOnBoard();
        board.init(gameConfiguration);

        int impossibleUpper =
                board.getUpperRow().getCharacters().size() +
                        board.getUpperRow().getBuildings().size() + 1;

        // position = 1, bottom = 0, upper = impossibile
        Action action = new Action(1, 0, impossibleUpper);

        Characters c1 = board.getUpperRow().getCharacters().get(0);

        List<Characters> selectedCharacters = new ArrayList<>();
        selectedCharacters.add(c1);

        List<Building> selectedBuildings = new ArrayList<>();

        assertThrows(NoValidActionException.class, () ->
                board.drawSetOfCard(action, selectedCharacters, selectedBuildings)
        );
    }

    @Test
    void drawSetOfCard_shouldRemoveCards_whenSelectionIsValid() throws Exception {
        CardOnBoard board = new CardOnBoard();
        board.init(gameConfiguration);

        Characters c1 = board.getUpperRow().getCharacters().get(0);
        Characters c2 = board.getUpperRow().getCharacters().get(1);

        // position = 1, bottom = 0, upper = 2
        Action action = new Action(1, 0, 2);

        assertEquals(2, action.getNumOfCardsFromUpperRow());
        assertEquals(0, action.getNumOfCardsFromBottomRow());

        List<Characters> selectedCharacters = new ArrayList<>();
        selectedCharacters.add(c1);
        selectedCharacters.add(c2);

        List<Building> selectedBuildings = new ArrayList<>();

        int upperBefore = board.getUpperRow().getCharacters().size();

        assertDoesNotThrow(() ->
                board.drawSetOfCard(action, selectedCharacters, selectedBuildings)
        );

        assertEquals(upperBefore - 2, board.getUpperRow().getCharacters().size());
        assertFalse(board.getUpperRow().getCharacters().contains(c1));
        assertFalse(board.getUpperRow().getCharacters().contains(c2));
    }

    @Test
    void drawSetOfCard_shouldAllowPass_whenNotEnoughCardsAndListsAreEmpty() throws Exception {
        CardOnBoard board = new CardOnBoard();
        GameConfiguration config = gameConfiguration;
        board.init(config);

        int impossibleUpper =
                board.getUpperRow().getCharacters().size() +
                        board.getUpperRow().getBuildings().size() + 1;

        // position = 1, bottom = 0, upper = impossibile
        Action action = new Action(1, 0, impossibleUpper);

        List<Characters> selectedCharacters = new ArrayList<>();
        List<Building> selectedBuildings = new ArrayList<>();

        assertDoesNotThrow(() ->
                board.drawSetOfCard(action, selectedCharacters, selectedBuildings)
        );
    }

}



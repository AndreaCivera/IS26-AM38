package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.board.deck.DeckType;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.Invention;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CardOnBoardTest {

    CardOnBoard cardOnBoard;
    BottomRow bottomRow;
    UpperRow upperRow;
    GameConfiguration gameConfiguration;
    Deck playDeck;
    Deck buildingDeck;

    @BeforeEach
    void setUp(){

        gameConfiguration = new GameConfiguration(2,2,"ciao");
        cardOnBoard = new CardOnBoard(gameConfiguration);
        bottomRow = new BottomRow();
        upperRow = new UpperRow();
        playDeck = new Deck(1,gameConfiguration.getNumOfPlayer(), DeckType.PLAYDECK);
        buildingDeck = new Deck(1,gameConfiguration.getNumOfPlayer(),DeckType.BUILDINGDECK);

    }

    @Test
    void init(){

        cardOnBoard.init(gameConfiguration);


        assertAll(
                // BottomRow: numPlayers + 1 Character
                () -> assertEquals(
                        gameConfiguration.getNumOfPlayer() + 1,
                        cardOnBoard.getBottomRow().getCharacters().size()
                ),
        // UpperRow: numPlayers + 4 tra Character + Event
                () -> assertEquals(gameConfiguration.getNumOfPlayer() + 4, cardOnBoard.getUpperRow().getCharacters().size()
                + cardOnBoard.getUpperRow().getEvents().size()),

        // sanity check
                ()-> assertNotNull(cardOnBoard.getPlayDeck()),
                ()-> assertNotNull(cardOnBoard.getBuildingDeck())
        );


    }

    @Test
    void refillUpperRowValid(){

        cardOnBoard.refillUpperRow();

        assertEquals(gameConfiguration.getNumOfPlayer() + 4, cardOnBoard.getUpperRow().getCharacters().size() + cardOnBoard.getBottomRow().getEvents().size() );


    }

    @Test
    void refillUpperRowInvalid(){

        //dovrei settare playdeck a null
        assertThrows(NoValidEraException.class, cardOnBoard::refillUpperRow);

    }

    @Test
    void getEvents(){
        Event event1 = new ShamanicRitual(2,10,-5);
        Event event2 = new Hunting(2,3,1);

        List<Event> events = List.of(event1,event2);

        cardOnBoard.getBottomRow().getEvents().add(event1);
        cardOnBoard.getBottomRow().getEvents().add(event2);

        assertEquals(events, cardOnBoard.getEvents());
    }

    @Test
    void setForNextTurn(){

        // Bottom
        Characters c1 = new Hunter(2, false);
        Event e1 = new Hunting(2, 3, 1);

        cardOnBoard.getBottomRow().addCard(c1);
        cardOnBoard.getBottomRow().addCard(e1);

        // Upper
        Characters c2 = new Inventor(1, Invention.BAKERY);
        Event e2 = new ShamanicRitual(2, 10, -5);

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
    void onChangeEra(){

        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6));
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5));

        List<Building> buildingsUpper = List.of(building1,building2);

        cardOnBoard.getUpperRow().addCard(building1);
        cardOnBoard.getUpperRow().addCard(building2);

        Building building3 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6));
        Building building4 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5));

        List<Building> buildingsBottom = List.of(building3,building4);

        cardOnBoard.getBottomRow().addCard(building3);
        cardOnBoard.getBottomRow().addCard(building4);
        cardOnBoard.onChangeEra();

        assertAll(
                () -> assertEquals(0, cardOnBoard.getUpperRow().getBuildings().size()),
                () -> assertEquals(buildingsUpper, cardOnBoard.getBottomRow().getBuildings())
        );



    }

    @Test
    void discardBottomRow(){

        Characters character1 = new Hunter(2,false);
        Characters character2 = new Inventor(1, Invention.BAKERY);

        bottomRow.addCard(character1);
        bottomRow.addCard(character2);

        cardOnBoard.discardBottomRow();

        assertEquals( 0, cardOnBoard.getBottomRow().getCharacters().size() );

    }


    @Test
    void moveBuildingToBottom(){

        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6));
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5));

        List<Building> buildings = List.of(building1,building2);

        cardOnBoard.addCard(building1);
        cardOnBoard.addCard(building2);

        // TODO per testare i metodi move puoi ricondurti a casi particolari di metodi pubblici come setForNextRound()
        cardOnBoard.moveBuildingUpperToBottom();

        assertAll(
                () -> assertEquals(0, cardOnBoard.getUpperRow().getBuildings().size()),
                ()-> assertEquals(buildings, cardOnBoard.getBottomRow().getBuildings())
        );

    }

    @Test
    void showUpperRow(){
        Characters character1 = new Hunter(2,false);
        Characters character2 = new Inventor(1, Invention.BAKERY);
        Event event1 = new ShamanicRitual(2,10,-5);
        Event event2 = new Hunting(2,3,1);
        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6));
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5));

        List<Card> cards = List.of(character1,character2,event1,event2,building1,building2);
        cardOnBoard.addCard(character1);
        cardOnBoard.addCard(character2);
        cardOnBoard.addCard(event1);
        cardOnBoard.addCard(event2);
        cardOnBoard.addCard(building1);
        cardOnBoard.addCard(building2);

        assertEquals(cards, cardOnBoard.showUpperRow());


    }

    @Test
    void showBottomRow(){

        Character character1 = new Hunter(2,false);
        Character character2 = new Inventor(1, Invention.BAKERY);
        Event event1 = new ShamanicRitual(2,10,-5);
        Event event2 = new Hunting(2,3,1);
        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6));
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5));

        List<Card> cards = List.of(character1,character2,event1,event2,building1,building2);
        cardOnBoard.getBottomRow().addCard(character1);
        cardOnBoard.getBottomRow().addCard(character2);
        cardOnBoard.getBottomRow().addCard(event1);
        cardOnBoard.getBottomRow().addCard(event2);
        cardOnBoard.getBottomRow().addCard(building1);
        cardOnBoard.getBottomRow().addCard(building2);

        assertEquals(cards, cardOnBoard.showBottomRow());


    }



    @Test
    void moveUpperToBottom(){


        Character character1 = new Hunter(2,false);
        Character character2 = new Inventor(1, Invention.BAKERY);
        Event event1 = new ShamanicRitual(2,10,-5);
        Event event2 = new Hunting(2,3,1);

        cardOnBoard.getUpperRow().addCard(character1);
        cardOnBoard.getUpperRow().addCard(character2);
        cardOnBoard.getUpperRow().addCard(event1);
        cardOnBoard.getUpperRow().addCard(event2);

        Character character3 = new Shaman(2,2);
        Character character4 = new Builder(2,new FoodPoint(-2),new PrestigePoint(3));
        Event event3 = new ShamanicRitual(2,10,-5);

        cardOnBoard.getBottomRow().addCard(character3);
        cardOnBoard.getBottomRow().addCard(character4);
        cardOnBoard.getBottomRow().addCard(event3);

        List<Event> events = List.of(event3,event2,event1);
        List<Character> characters = List.of(character4,character3,character2,character1);
        cardOnBoard.moveUpperToBottomRow();

        assertAll(
                () -> assertEquals(0, cardOnBoard.getUpperRow().getBuildings().size()),
                () -> assertEquals(new HashSet<>(characters), new HashSet<>(cardOnBoard.getBottomRow().getCharacters())),
                () -> assertEquals(new HashSet<>(events), new HashSet<>(cardOnBoard.getBottomRow().getEvents()))
        );

    }



}
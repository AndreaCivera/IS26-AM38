package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.board.deck.DeckType;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnShamanicRitual;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.events.CavePainting;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.exceptions.NoValidDrawnCardException;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.CardId;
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
    UpperRow cardFromUpperRow;
    BottomRow cardFromBottomRow;
    Deck playDeck;
    Deck buildingDeck;
    Integer numOfPlayers;
    GameConfiguration gameConfiguration;

    @BeforeEach
    void setUp() {

        cardOnBoard = new CardOnBoard();
        cardFromUpperRow = new UpperRow();
        cardFromBottomRow = new BottomRow();

        gameConfiguration = new GameConfiguration(2,1,"game1");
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
    void refillUpperRowInvalid(){

        cardOnBoard.init(gameConfiguration);
        cardOnBoard.getPlayDeck().getCardList().clear();


        assertThrows(NoValidEraException.class, () -> {
            cardOnBoard.refillUpperRow();
        });


    }

    @Test
    void moveBuildingUpperToBottom(){

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(b1);

        Building b2 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6), CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(b2);

        //cardOnBoard.moveBuildingUpperToBottom();    it's private

        assertAll(

                () -> assertEquals(0, cardOnBoard.getUpperRow().getBuildings().size()),

                () -> assertEquals(b1, cardOnBoard.getBottomRow().getBuildings().getFirst()),
                () -> assertEquals(b2, cardOnBoard.getBottomRow().getBuildings().getLast())

        );

    }

    @Test
    void moveUpperToBottom(){

        Characters c1 = new Hunter(2,false, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c1);

        Event e1 = new Hunting(3,3,1, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(e1);

        //cardOnBoard.moveUpperToBottomRow();  it's private

        assertAll(
                () -> assertEquals(0, cardOnBoard.getUpperRow().getCharacters().size()),
                () -> assertEquals(0, cardOnBoard.getUpperRow().getEvents().size()),

                () -> assertEquals(c1, cardOnBoard.getBottomRow().getCharacters().getFirst()),
                () -> assertEquals(e1, cardOnBoard.getBottomRow().getEvents().getFirst())
        );

    }

    @Test
    void onChangeEra(){

        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6), CardId.TEST_UNIT);
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5), CardId.TEST_UNIT);

        List<Building> buildingsUpper = List.of(building1,building2);

        cardOnBoard.getUpperRow().addCard(building1);
        cardOnBoard.getUpperRow().addCard(building2);

        Building building3 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6), CardId.TEST_UNIT);
        Building building4 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5), CardId.TEST_UNIT);

        List<Building> buildingsBottom = List.of(building3,building4);

        cardOnBoard.getBottomRow().addCard(building3);
        cardOnBoard.getBottomRow().addCard(building4);
        //cardOnBoard.onChangeEra(); it's private

        assertAll(
                () -> assertEquals(0, cardOnBoard.getUpperRow().getBuildings().size()),
                () -> assertEquals(buildingsUpper, cardOnBoard.getBottomRow().getBuildings())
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

        Characters c3 = new Inventor(3,Invention.BAKERY, CardId.TEST_UNIT);
        cardOnBoard.getUpperRow().addCard(c3);

        Building b1 = new BuildingOnEndGameEffect(3,new PrestigePoint(25),BuildingEffectName.PRESTIGE_POINT_ENDGAME,new FoodPoint(10), CardId.TEST_UNIT);
        cardOnBoard.getBottomRow().addCard(b1);

        List<Characters> selChar = List.of(c1,c2);
        List<Building> selBuil = List.of(b1);



        assertThrows(NoValidDrawnCardException.class, () ->  cardOnBoard.drawSetOfCard(action,selChar,selBuil));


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

}



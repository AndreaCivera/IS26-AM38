package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.model.board.cardOnBoard.UpperRow;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UpperRowTest {
    UpperRow upperRow;

    @BeforeEach
    void setUp() {
        upperRow = new UpperRow();
    }

    @Test
    void getInitialCharacters() {

        assertEquals(0, upperRow.getCharacters().size());

    }

    @Test
    void addCharacterCard(){

        Characters character1 = new Hunter(2,false, CardId.TEST_UNIT);
        Characters character2 = new Inventor(1, Invention.BAKERY, CardId.TEST_UNIT);

        List<Characters> characters = List.of(character1, character2);

        upperRow.addCard(character1);
        upperRow.addCard(character2);

        assertEquals(characters, upperRow.getCharacters());

    }

    @Test
    void getInitialEvents() {
        assertEquals(0, upperRow.getEvents().size());
    }

    @Test
    void getInitialBuilding() {
        assertEquals(0, upperRow.getBuildings().size());
    }


    @Test
    void addEventCard(){

        Event event1 = new ShamanicRitual(2,10,-5, CardId.TEST_UNIT);
        Event event2 = new Hunting(2,3,1, CardId.TEST_UNIT);

        List<Event> events = List.of(event1, event2);

        upperRow.addCard(event1);
        upperRow.addCard(event2);

        assertEquals(events, upperRow.getEvents());

    }

    @Test
    void addBuildingCard(){

        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6), CardId.TEST_UNIT);
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5), CardId.TEST_UNIT);

        List<Building> buildings = List.of(building1, building2);

        upperRow.addCard(building1);
        upperRow.addCard(building2);

        assertEquals(buildings, upperRow.getBuildings());
    }

}


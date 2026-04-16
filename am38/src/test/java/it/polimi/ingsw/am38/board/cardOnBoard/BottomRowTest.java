package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.characters.Hunter;
import it.polimi.ingsw.am38.card.characters.Inventor;
import it.polimi.ingsw.am38.card.characters.Shaman;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.utilities.Invention;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BottomRowTest {

    BottomRow bottomRow;

    @BeforeEach
    void setUp() {
        bottomRow = new BottomRow();
    }

    @Test
    void getInitialCharacters() {

        assertEquals(0, bottomRow.getCharacters().size());

    }

    @Test
    void addCharacterCard(){

        Characters character1 = new Hunter(2,false, CardId.TEST_UNIT);
        Characters character2 = new Inventor(1, Invention.BAKERY, CardId.TEST_UNIT);

        List<Characters> characters = List.of(character1, character2);

        bottomRow.addCard(character1);
        bottomRow.addCard(character2);

        assertEquals(characters, bottomRow.getCharacters());

    }

    @Test
    void getInitialEvents() {

        assertEquals(0, bottomRow.getCharacters().size());

    }

    @Test
    void addEventCard(){

        Event event1 = new ShamanicRitual(2,10,-5,CardId.TEST_UNIT);
        Event event2 = new Hunting(2,3,1,CardId.TEST_UNIT);

        List<Event> events = List.of(event1, event2);

        bottomRow.addCard(event1);
        bottomRow.addCard(event2);

        assertEquals(events, bottomRow.getEvents());

    }

    @Test
    void getInitialBuilding() {

        assertEquals(0, bottomRow.getCharacters().size());

    }

    @Test
    void addBuildingCard(){

        Building building1 = new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,new FoodPoint(6),CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW);
        Building building2 = new BuildingOnCavePainting(2,new PrestigePoint(6),BuildingEffectName.CAVE_PAINTING_EVENT,new FoodPoint(5), CardId.BUILDING_E2_CAVE_PAINTING_EVENT);

        List<Building> buildings = List.of(building1, building2);

        bottomRow.addCard(building1);
        bottomRow.addCard(building2);

        assertEquals(buildings, bottomRow.getBuildings());
    }

}


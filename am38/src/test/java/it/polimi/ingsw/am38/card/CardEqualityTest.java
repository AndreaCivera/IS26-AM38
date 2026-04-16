package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.utilities.CardId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardEqualityTest {

    @Test
    void sameCardsShouldBeEqual() {
        Hunter h1 = new Hunter(1, true, CardId.TEST_UNIT);
        Hunter h2 = new Hunter(1, true, CardId.TEST_UNIT);

        assertEquals(h1, h2);
    }

    @Test
    void cardsWithDifferentEraShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true, CardId.TEST_UNIT);
        Hunter h2 = new Hunter(2, true, CardId.TEST_UNIT);
        assertNotEquals(h1, h2);
    }

    @Test
    void cardsWithDifferentAttributesShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true, CardId.TEST_UNIT);
        Hunter h2 = new Hunter(1, false, CardId.TEST_UNIT);

        assertNotEquals(h1, h2);
    }

    @Test
    void cardsOfDifferentClassesShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true, CardId.TEST_UNIT);
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        assertNotEquals(h1, artist);
    }

    @Test
    void equalCardsShouldHaveSameHashCode() {
        Hunting e1 = new Hunting(1,2,1, CardId.TEST_UNIT);
        Hunting e2 = new Hunting(1,2,1, CardId.TEST_UNIT);

        assertEquals(e1.hashCode(), e2.hashCode());
        assertEquals(e1, e2);
    }

    @Test
    void buildingsWithSameAttributesShouldBeEqual() {
        Building b1 = new Building(
                1,
                new PrestigePoint(5),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                new FoodPoint(2),
                CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION
        ) {
            @Override
            public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
            }
        };
        Building b2 = new Building(
                1,
                new PrestigePoint(5),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                new FoodPoint(2),
                CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION
        ){
            @Override
            public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor){}
        };

        assertEquals(b1, b2);
    }
}

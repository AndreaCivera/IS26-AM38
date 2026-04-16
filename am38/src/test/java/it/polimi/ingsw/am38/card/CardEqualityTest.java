package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.events.Hunting;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardEqualityTest {

    @Test
    void sameCardsShouldBeEqual() {
        Hunter h1 = new Hunter(1, true);
        Hunter h2 = new Hunter(1, true);

        assertEquals(h1, h2);
    }

    @Test
    void cardsWithDifferentEraShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true);
        Hunter h2 = new Hunter(2, true);
        assertNotEquals(h1, h2);
    }

    @Test
    void cardsWithDifferentAttributesShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true);
        Hunter h2 = new Hunter(1, false);

        assertNotEquals(h1, h2);
    }

    @Test
    void cardsOfDifferentClassesShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true);
        Artist artist = new Artist(1);

        assertNotEquals(h1, artist);
    }

    @Test
    void equalCardsShouldHaveSameHashCode() {
        Hunting e1 = new Hunting(1,2,1);
        Hunting e2 = new Hunting(1,2,1);

        assertEquals(e1.hashCode(), e2.hashCode());
        assertEquals(e1, e2);
    }

    @Test
    void buildingsWithSameAttributesShouldBeEqual() {
        Building b1 = new Building(
                1,
                new PrestigePoint(5),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                new FoodPoint(2)
        ){
            @Override
            public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor){}
        };
        Building b2 = new Building(
                1,
                new PrestigePoint(5),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                new FoodPoint(2)
        ){
            @Override
            public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor){}
        };

        assertEquals(b1, b2);
    }
}

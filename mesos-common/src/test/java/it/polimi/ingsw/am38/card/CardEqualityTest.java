package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;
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
        Hunter h2 = new Hunter(2, true, CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4);
        assertNotEquals(h1, h2);
    }

    @Test
    void cardsWithDifferentAttributesShouldNotBeEqual() {
        Hunter h1 = new Hunter(1, true, CardId.TEST_UNIT);
        Hunter h2 = new Hunter(1, false, CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4);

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

    private static class MockBuilding extends Building {
        public MockBuilding(Integer era, PrestigePoint p, BuildingEffectName e, FoodPoint f, CardId id) {
            super(era, p, e, f, id);
        }
        @Override public void addBuildingOnPlay(IBuildingOnPlayVisitor v) {}
    }

    @Test
    void buildingsWithSameAttributesShouldBeEqual() {
        Building b1 = new MockBuilding(1, new PrestigePoint(5), BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, new FoodPoint(2), CardId.TEST_UNIT);
        Building b2 = new MockBuilding(1, new PrestigePoint(5), BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, new FoodPoint(2), CardId.TEST_UNIT);

        assertEquals(b1, b2);
    }
}

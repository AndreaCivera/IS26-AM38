package it.polimi.ingsw.am38.model.card.buildings;

import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTest {

    private BuildingOnDrawEffect building;
    private PlayerHand playerHand;
    private FakeVisitor visitor;

    @BeforeEach
    void setUp() {
        playerHand = new PlayerHand(new Totem("TEST", ColorType.WHITE));
        visitor = new FakeVisitor();

        building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(5),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, // usa uno reale
                new FoodPoint(3),
                CardId.TEST_UNIT
        );
    }

    @Test
    void onDraw_shouldReduceFood_addPrestige_andRegisterListener() throws NotEnoughFoodException {
        playerHand.getScoringTable().addFoodPoints(new FoodPoint(5));

        int initialFood = playerHand.getScoringTable().getFoodPoints().getValue();

        building.onDraw(playerHand, visitor);

        int finalFood = playerHand.getScoringTable().getFoodPoints().getValue();
        assertEquals(initialFood - 3, finalFood);

        PrestigePoint prestige =
                playerHand.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);

        assertEquals(5, prestige.getValue());

        assertTrue(visitor.onDrawRegistered);
        assertSame(building, visitor.registeredEffect);
    }

    @Test
    void applyEffect_shouldNotThrow() throws NotEnoughFoodException {
        playerHand.getScoringTable().addFoodPoints(new FoodPoint(5));

        building.onDraw(playerHand, visitor);

        assertDoesNotThrow(() -> building.applyEffect());
    }

    @Test
    void getRequiredFood_shouldReturnCorrectValue() {
        assertEquals(3, building.getRequiredFood().getValue());
    }

    // =========================
    // Fake Visitor realistico
    // =========================

    static class FakeVisitor implements IBuildingOnPlayVisitor {

        boolean onDrawRegistered = false;
        BuildingOnDrawEffect registeredEffect = null;

        @Override
        public void addBuildingAsListener(BuildingOnDrawEffect building) {
            onDrawRegistered = true;
            registeredEffect = building;
        }

        @Override
        public void addBuildingAsListener(
                it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect b) {
        }

        @Override
        public void addBuildingAsListener(
                it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect b) {
        }
    }
}
package it.polimi.ingsw.am38.model.card.buildings;

import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingFlowTest {

    private PlayerHand player;
    private FakeVisitor visitor;

    @BeforeEach
    void setUp() {
        player = new PlayerHand(new Totem("TEST", ColorType.WHITE));
        player.getScoringTable().addFoodPoints(new FoodPoint(10));
        visitor = new FakeVisitor();
    }

    @Test
    void onDraw_shouldPayRequiredFood() throws NotEnoughFoodException {
        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertEquals(7, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void onDraw_shouldApplyBuilderDiscount() throws NotEnoughFoodException {
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, -2);

        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(5),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertEquals(7, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void onDraw_shouldNeverMakeEffectiveCostNegative() throws NotEnoughFoodException {
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, -99);

        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertEquals(10, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void onDraw_shouldAddPrintedPrestigeToBuildingEndGameBonus() throws NotEnoughFoodException {
        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(8),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        PrestigePoint bonus =
                player.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);

        assertEquals(8, bonus.getValue());
    }

    @Test
    void onDraw_shouldRegisterOnDrawBuilding() throws NotEnoughFoodException {
        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertSame(building, visitor.onDrawBuilding);
        assertNull(visitor.onEndGameBuilding);
        assertNull(visitor.onEventBuilding);
    }

    @Test
    void onDraw_shouldRegisterEndGameBuilding() throws NotEnoughFoodException {
        BuildingOnEndGameEffect building = new BuildingOnEndGameEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertNull(visitor.onDrawBuilding);
        assertSame(building, visitor.onEndGameBuilding);
        assertNull(visitor.onEventBuilding);
    }

    @Test
    void onDraw_shouldRegisterEventBuilding() throws NotEnoughFoodException {
        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);

        assertNull(visitor.onDrawBuilding);
        assertNull(visitor.onEndGameBuilding);
        assertSame(building, visitor.onEventBuilding);
    }

    @Test
    void applyEffect_shouldUseOwnerSetByOnDraw() throws NotEnoughFoodException {
        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        building.onDraw(player, visitor);
        building.applyEffect();

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRACARD));
    }

    private static class FakeVisitor implements IBuildingOnPlayVisitor {

        BuildingOnDrawEffect onDrawBuilding;
        BuildingOnEndGameEffect onEndGameBuilding;
        BuildingOnEventEffect onEventBuilding;

        @Override
        public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
            this.onDrawBuilding = buildingOnDrawEffect;
        }

        @Override
        public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect) {
            this.onEndGameBuilding = buildingOnEndGameEffect;
        }

        @Override
        public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect) {
            this.onEventBuilding = buildingOnEventEffect;
        }
    }
}
package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.utilities.CardId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BuilderTest extends BaseCharactersTest {

    @Test
    void builderDiscount_shouldStartAtZero(){
        assertEquals(0, modifierTable.get(ModifierKey.BUILDERDISCOUNT));
    }

    @Test
    void builderEndGameBonus_shouldStartAtZero(){
        assertEquals(0, modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS).getValue());
    }

    @Test
    void onDrawFromCardOnBoard_shouldIncrementBuilderCount(){
        Builder builder = new Builder(1, new FoodPoint(2), new PrestigePoint(3), CardId.TEST_UNIT);

        builder.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.BUILDER));
    }

    @Test
    void onDrawFromCardOnBoard_shouldIncreaseBuilderDiscount(){
        Builder builder = new Builder(1, new FoodPoint(2), new PrestigePoint(3), CardId.TEST_UNIT);

        builder.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, modifierTable.get(ModifierKey.BUILDERDISCOUNT));
    }

    @Test
    void onDrawFromCardOnBoard_shouldIncreaseBuilderEndGameBonus(){
        Builder builder = new Builder(1, new FoodPoint(2), new PrestigePoint(3), CardId.TEST_UNIT);

        builder.onDrawFromCardOnBoard(playerHand);

        assertEquals(3, modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS).getValue());
    }

    @Test
    void drawingMultipleBuilders_shouldAccumulateDiscountAndEndGameBonus(){
        Builder firstBuilder = new Builder(1, new FoodPoint(2), new PrestigePoint(3), CardId.TEST_UNIT);
        Builder secondBuilder = new Builder(2, new FoodPoint(1), new PrestigePoint(4), CardId.TEST_UNIT);

        firstBuilder.onDrawFromCardOnBoard(playerHand);
        secondBuilder.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.BUILDER));
        assertEquals(3, modifierTable.get(ModifierKey.BUILDERDISCOUNT));
        assertEquals(7, modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS).getValue());
    }
}

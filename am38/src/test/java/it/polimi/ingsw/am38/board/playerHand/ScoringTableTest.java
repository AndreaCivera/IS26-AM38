package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringTableTest {

    private ScoringTable scoringTable;

    @BeforeEach
    void setUp() {
        scoringTable = new ScoringTable();
    }

    @Test
    void constructor_shouldInitializePointsAndMaps() {
        assertEquals(0, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
        assertNotNull(scoringTable.getModifiers());
        assertNotNull(scoringTable.getNumOfCharactersMap());
        assertNotNull(scoringTable.getNumOfInventionsMap());

        for (CharacterType type : CharacterType.values()) {
            assertEquals(0, scoringTable.getNumOfCharacters(type));
        }
    }

    @Test
    void putAndGet_shouldUseModifierTable() {
        scoringTable.put(ModifierKey.SHAMANSTARS, 5);
        scoringTable.put(ModifierKey.EXTRACARD, true);
        scoringTable.put(ModifierKey.BONUSBUILDINGENDGAME, new PrestigePoint(12));

        assertEquals(5, scoringTable.get(ModifierKey.SHAMANSTARS));
        assertTrue(scoringTable.get(ModifierKey.EXTRACARD));
        assertEquals(12, scoringTable.get(ModifierKey.BONUSBUILDINGENDGAME).getValue());
    }

    @Test
    void addPrestigePoints_shouldIncreasePrestigePoints() {
        scoringTable.addPrestigePoints(new PrestigePoint(3));
        scoringTable.addPrestigePoints(new PrestigePoint(2));

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void addFoodPoints_shouldIncreaseFoodPoints() {
        scoringTable.addFoodPoints(new FoodPoint(3));
        scoringTable.addFoodPoints(new FoodPoint(2));

        assertEquals(5, scoringTable.getFoodPoints().getValue());
    }

    @Test
    void getTotalCharacters_shouldReturnSumOfAllCharacters() {
        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.PICKER);

        assertEquals(4, scoringTable.getTotalCharacters());
    }

    @Test
    void getNumOfCharacters_shouldReturnCharacterCount() {
        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.BUILDER);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.BUILDER));
    }

    @Test
    void incrementCharacters_shouldInitializeMissingCharacterEntryAndIncrement() {
        scoringTable.getNumOfCharactersMap().remove(CharacterType.BUILDER);

        scoringTable.incrementCharacters(CharacterType.BUILDER);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.BUILDER));
    }

    @Test
    void incrementInventions_shouldIncrementInventionCount() {
        scoringTable.incrementInventions(Invention.BAKERY);
        scoringTable.incrementInventions(Invention.BAKERY);

        assertEquals(2, scoringTable.getNumOfInventionsMap().get(Invention.BAKERY));
    }

    @Test
    void getNumOfInventions_shouldReturnZeroWhenInventionIsMissing() {
        assertEquals(0, scoringTable.getNumOfInventions(Invention.BAKERY));
    }

    @Test
    void getNumOfInventions_shouldReturnInventionCount() {
        scoringTable.incrementInventions(Invention.BAKERY);
        scoringTable.incrementInventions(Invention.BAKERY);

        assertEquals(2, scoringTable.getNumOfInventions(Invention.BAKERY));
    }

    @Test
    void defaultsAndMutations() {
        ScoringTable table = new ScoringTable();
        assertEquals(0, table.getFoodPoints().getValue());
        assertEquals(0, table.getPrestigePoints().getValue());
        assertEquals(1, table.getModifiers().get(ModifierKey.SHAMANICRITUALMULTIPLIER));
        assertEquals(CharacterType.values().length, table.getNumOfCharactersMap().size());
        for (Integer v : table.getNumOfCharactersMap().values())
            assertEquals(0, v);
        table.incrementCharacters(CharacterType.HUNTER);
        table.incrementCharacters(CharacterType.HUNTER);
        assertEquals(2, table.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(2, table.getTotalCharacters());
        table.incrementInventions(Invention.MUSIC);
        table.incrementInventions(Invention.MUSIC);
        assertEquals(2, table.getNumOfInventions(Invention.MUSIC));
        table.addFoodPoints(new FoodPoint(5));
        table.addPrestigePoints(new PrestigePoint(3));
        assertEquals(5, table.getFoodPoints().getValue());
        assertEquals(3, table.getPrestigePoints().getValue());
        table.put(ModifierKey.BUILDERDISCOUNT, 2);
        assertEquals(2, table.get(ModifierKey.BUILDERDISCOUNT));
    }
}
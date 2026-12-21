package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModifierTableTest {

    @Test
    void constructor_shouldInitializeDefaultValues() {
        ModifierTable table = new ModifierTable();

        assertEquals(1, table.get(ModifierKey.SHAMANICRITUALMULTIPLIER));
        assertFalse(table.get(ModifierKey.EXTRACARD));
        assertEquals(0, table.get(ModifierKey.BUILDERDISCOUNT));
        assertFalse(table.get(ModifierKey.ISINVENTOR));
        assertEquals(0, table.get(ModifierKey.SHAMANSTARS));
        assertFalse(table.get(ModifierKey.EXTRAFOODONBIDDINGTRAIL));
        assertFalse(table.get(ModifierKey.SHAMANIMMUNITY));
        assertFalse(table.get(ModifierKey.SETCHARACTERFLAG));
        assertEquals(0, table.get(ModifierKey.BONUSBUILDINGENDGAME).getValue());
        assertEquals(0, table.get(ModifierKey.BUILDERSENDGAMEBONUS).getValue());
    }

    @Test
    void put_shouldUpdateIntegerModifier() {
        ModifierTable table = new ModifierTable();

        table.put(ModifierKey.SHAMANSTARS, 3);

        assertEquals(3, table.get(ModifierKey.SHAMANSTARS));
    }

    @Test
    void put_shouldUpdateBooleanModifier() {
        ModifierTable table = new ModifierTable();

        table.put(ModifierKey.EXTRACARD, true);

        assertTrue(table.get(ModifierKey.EXTRACARD));
    }

    @Test
    void put_shouldUpdatePrestigePointModifier() {
        ModifierTable table = new ModifierTable();

        table.put(ModifierKey.BONUSBUILDINGENDGAME, new PrestigePoint(10));

        assertEquals(10, table.get(ModifierKey.BONUSBUILDINGENDGAME).getValue());
    }

    @Test
    void put_withWrongType_shouldThrowClassCastException() {
        ModifierTable table = new ModifierTable();

        assertThrows(
                ClassCastException.class,
                () -> table.put((ModifierKey) ModifierKey.SHAMANSTARS, true)
        );
    }

    @Test
    void defaultsAndPutGet() {
        ModifierTable mt = new ModifierTable();
        assertEquals(1, mt.get(ModifierKey.SHAMANICRITUALMULTIPLIER));
        assertFalse(mt.get(ModifierKey.EXTRACARD));
        assertEquals(0, mt.get(ModifierKey.BUILDERDISCOUNT));
        assertFalse(mt.get(ModifierKey.ISINVENTOR));
        assertEquals(0, mt.get(ModifierKey.SHAMANSTARS));
        mt.put(ModifierKey.SHAMANICRITUALMULTIPLIER, 5);
        mt.put(ModifierKey.EXTRACARD, true);
        mt.put(ModifierKey.BUILDERDISCOUNT, 3);
        assertEquals(5, mt.get(ModifierKey.SHAMANICRITUALMULTIPLIER));
        assertTrue(mt.get(ModifierKey.EXTRACARD));
        assertEquals(3, mt.get(ModifierKey.BUILDERDISCOUNT));
    }
}
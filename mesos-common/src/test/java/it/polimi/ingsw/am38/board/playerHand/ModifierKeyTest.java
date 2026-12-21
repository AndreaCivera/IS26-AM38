package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModifierKeyTest {

    @Test
    void getType_shouldReturnCorrectType() {
        assertEquals(Integer.class, ModifierKey.SHAMANICRITUALMULTIPLIER.getType());
        assertEquals(Boolean.class, ModifierKey.SHAMANIMMUNITY.getType());
        assertEquals(Integer.class, ModifierKey.SHAMANSTARS.getType());
        assertEquals(Boolean.class, ModifierKey.EXTRACARD.getType());
        assertEquals(Boolean.class, ModifierKey.ISINVENTOR.getType());
        assertEquals(Boolean.class, ModifierKey.SETCHARACTERFLAG.getType());
        assertEquals(Integer.class, ModifierKey.BUILDERDISCOUNT.getType());
        assertEquals(Boolean.class, ModifierKey.EXTRAFOODONBIDDINGTRAIL.getType());
        assertEquals(PrestigePoint.class, ModifierKey.BONUSBUILDINGENDGAME.getType());
        assertEquals(PrestigePoint.class, ModifierKey.BUILDERSENDGAMEBONUS.getType());
    }

    @Test
    void toString_shouldReturnKeyName() {
        assertEquals("SHAMANICRITUALMULTIPLIER", ModifierKey.SHAMANICRITUALMULTIPLIER.toString());
        assertEquals("SHAMANIMMUNITY", ModifierKey.SHAMANIMMUNITY.toString());
        assertEquals("SHAMANSTARS", ModifierKey.SHAMANSTARS.toString());
        assertEquals("EXTRACARD", ModifierKey.EXTRACARD.toString());
        assertEquals("ISINVENTOR", ModifierKey.ISINVENTOR.toString());
        assertEquals("SETCHARACTERFLAG", ModifierKey.SETCHARACTERFLAG.toString());
        assertEquals("BUILDERDISCOUNT", ModifierKey.BUILDERDISCOUNT.toString());
        assertEquals("EXTRAFOODONBIDDINGTRAIL", ModifierKey.EXTRAFOODONBIDDINGTRAIL.toString());
        assertEquals("BONUSBUILDINGENDGAME", ModifierKey.BONUSBUILDINGENDGAME.toString());
        assertEquals("BUILDERSENDGAMEBONUS", ModifierKey.BUILDERSENDGAMEBONUS.toString());
    }
}
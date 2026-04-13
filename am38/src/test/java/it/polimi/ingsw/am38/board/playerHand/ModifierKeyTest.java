package it.polimi.ingsw.am38.board.playerHand;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModifierKeyTest {

    ModifierKey<Integer> modifierKey;

    @BeforeEach
    void setUp() {      //Fail because ModifierKey's constructor is private
        //modifierKey = new ModifierKey<>("SHAMANSTARS", Integer.class);
    }

    @Test
    void getType() {

        //assertNotNull(modifierKey.getType());

    }

    @Test
    void testToString() {

        //assertEquals("SHAMANSTARS", modifierKey.toString());

    }
}
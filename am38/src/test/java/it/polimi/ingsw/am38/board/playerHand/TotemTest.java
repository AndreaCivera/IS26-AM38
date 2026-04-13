package it.polimi.ingsw.am38.board.playerHand;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TotemTest {

    Totem totem;

    @BeforeEach
    void setUp() {
        totem = new Totem("player1", ColorType.ORANGE);
    }

    @Test
    void getColor() {

        assertEquals(ColorType.ORANGE, totem.getColor());

    }

    @Test
    void getId() {
        Totem t1 = new Totem("player1", ColorType.ORANGE);
        Totem t2 = new Totem("player2", ColorType.ORANGE);

        assertNotEquals(t1.getId(), t2.getId());
    }

    @Test
    void getPlayerName() {
        assertEquals("player1", totem.getPlayerName());
    }
}
package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class TotemTest {

    private Totem totem;

    @BeforeEach
    void setUp() {
        totem = new Totem("player1", ColorType.ORANGE);
    }

    @Test
    void constructor_shouldInitializeFields() {
        assertEquals("player1", totem.getPlayerName());
        assertEquals(ColorType.ORANGE, totem.getColor());
        assertNotNull(totem.getId());
    }

    @Test
    void jsonConstructor_shouldInitializeFieldsWithGivenId() {
        BigInteger id = BigInteger.valueOf(12345);

        Totem jsonTotem = new Totem("player2", ColorType.BLACK, id);

        assertEquals("player2", jsonTotem.getPlayerName());
        assertEquals(ColorType.BLACK, jsonTotem.getColor());
        assertEquals(id, jsonTotem.getId());
    }

    @Test
    void equals_shouldReturnTrueWhenSameObject() {
        assertEquals(totem, totem);
    }

    @Test
    void equals_shouldReturnFalseWhenNull() {
        assertNotEquals(null, totem);
    }

    @Test
    void equals_shouldReturnFalseWhenDifferentClass() {
        assertNotEquals("not a totem", totem);
    }

    @Test
    void equals_shouldReturnTrueWhenSameId() {
        BigInteger id = BigInteger.valueOf(999);

        Totem first = new Totem("player1", ColorType.ORANGE, id);
        Totem second = new Totem("player2", ColorType.BLACK, id);

        assertEquals(first, second);
    }

    @Test
    void equals_shouldReturnFalseWhenDifferentId() {
        Totem first = new Totem("player1", ColorType.ORANGE, BigInteger.ONE);
        Totem second = new Totem("player1", ColorType.ORANGE, BigInteger.TWO);

        assertNotEquals(first, second);
    }

    @Test
    void hashCode_shouldBeEqualWhenIdIsEqual() {
        BigInteger id = BigInteger.valueOf(123);

        Totem first = new Totem("player1", ColorType.ORANGE, id);
        Totem second = new Totem("player2", ColorType.BLACK, id);

        assertEquals(first.hashCode(), second.hashCode());
    }
}
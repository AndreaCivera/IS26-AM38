package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColorTypeTest {

    @Test
    void getColors_shouldReturnAllColorsInOrder() {
        assertEquals(
                List.of(
                        ColorType.YELLOW,
                        ColorType.ORANGE,
                        ColorType.CYAN,
                        ColorType.BLACK,
                        ColorType.WHITE
                ),
                ColorType.getColors()
        );
    }

    @Test
    void valueOf_shouldReturnCorrectColor() {
        assertEquals(ColorType.YELLOW, ColorType.valueOf("YELLOW"));
        assertEquals(ColorType.ORANGE, ColorType.valueOf("ORANGE"));
        assertEquals(ColorType.CYAN, ColorType.valueOf("CYAN"));
        assertEquals(ColorType.BLACK, ColorType.valueOf("BLACK"));
        assertEquals(ColorType.WHITE, ColorType.valueOf("WHITE"));
    }

    @Test
    void values_shouldContainAllColors() {
        assertArrayEquals(
                new ColorType[]{
                        ColorType.YELLOW,
                        ColorType.ORANGE,
                        ColorType.CYAN,
                        ColorType.BLACK,
                        ColorType.WHITE
                },
                ColorType.values()
        );
    }
}
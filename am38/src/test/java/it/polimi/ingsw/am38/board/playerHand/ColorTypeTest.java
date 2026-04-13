package it.polimi.ingsw.am38.board.playerHand;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColorTypeTest {

    @Test
    void getColors() {

        List<ColorType> expected = List.of(
                ColorType.YELLOW,
                ColorType.ORANGE,
                ColorType.CYAN,
                ColorType.BLACK,
                ColorType.WHITE
        );

        assertEquals(expected, ColorType.getColors());
    }

    @Test
    void values() {
    }

    @Test
    void valueOf() {
    }
}
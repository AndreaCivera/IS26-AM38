package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrestigePointTest {

    @Test
    void constructor_shouldSetInitialValue() {
        PrestigePoint prestigePoint = new PrestigePoint(7);

        assertEquals(7, prestigePoint.getValue());
    }

    @Test
    void add_shouldIncreaseValue() {
        PrestigePoint prestigePoint = new PrestigePoint(7);

        prestigePoint.add(new PrestigePoint(4));

        assertEquals(11, prestigePoint.getValue());
    }
}
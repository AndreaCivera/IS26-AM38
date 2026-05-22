package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoodPointTest {

    @Test
    void constructor_shouldSetInitialValue() {
        FoodPoint foodPoint = new FoodPoint(5);

        assertEquals(5, foodPoint.getValue());
    }

    @Test
    void add_shouldIncreaseValue() {
        FoodPoint foodPoint = new FoodPoint(5);

        foodPoint.add(new FoodPoint(3));

        assertEquals(8, foodPoint.getValue());
    }
}
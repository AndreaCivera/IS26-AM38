package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderPathTest {

    // =============================
    // CONSTRUCTOR
    // =============================

    @Test
    void constructor_withInvalidNumberOfPlayers_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new OrderPath(1));

        assertThrows(IllegalArgumentException.class,
                () -> new OrderPath(6));
    }

    // =============================
    // FOOD BONUSES
    // =============================

    @Test
    void constructor_twoPlayers_initializesCorrectFoodBonuses() {
        OrderPath orderPath = new OrderPath(2);

        assertEquals(2, orderPath.getNumOfCells());
        assertEquals(1, orderPath.getOrderPathCell(0).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(1).getFoodGains().getValue());
    }

    @Test
    void constructor_threePlayers_initializesCorrectFoodBonuses() {
        OrderPath orderPath = new OrderPath(3);

        assertEquals(3, orderPath.getNumOfCells());
        assertEquals(2, orderPath.getOrderPathCell(0).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(1).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(2).getFoodGains().getValue());
    }

    @Test
    void constructor_fourPlayers_initializesCorrectFoodBonuses() {
        OrderPath orderPath = new OrderPath(4);

        assertEquals(4, orderPath.getNumOfCells());
        assertEquals(2, orderPath.getOrderPathCell(0).getFoodGains().getValue());
        assertEquals(1, orderPath.getOrderPathCell(1).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(2).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(3).getFoodGains().getValue());
    }

    @Test
    void constructor_fivePlayers_initializesCorrectFoodBonuses() {
        OrderPath orderPath = new OrderPath(5);

        assertEquals(5, orderPath.getNumOfCells());
        assertEquals(3, orderPath.getOrderPathCell(0).getFoodGains().getValue());
        assertEquals(1, orderPath.getOrderPathCell(1).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(2).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(3).getFoodGains().getValue());
        assertEquals(0, orderPath.getOrderPathCell(4).getFoodGains().getValue());
    }

    // =============================
    // TOTEM PLACEMENT
    // =============================

    @Test
    void placeTotem_placesTotemInFirstFreeCell() {
        OrderPath orderPath = new OrderPath(3);

        int firstIndex = orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));
        int secondIndex = orderPath.placeTotem(new Totem("Player2", ColorType.ORANGE));

        assertEquals(0, firstIndex);
        assertEquals(1, secondIndex);
        assertFalse(orderPath.getOrderPathCell(0).isFree());
        assertFalse(orderPath.getOrderPathCell(1).isFree());
        assertTrue(orderPath.getOrderPathCell(2).isFree());
    }

    @Test
    void placeTotem_whenFull_throwsException() {
        OrderPath orderPath = new OrderPath(2);

        orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));
        orderPath.placeTotem(new Totem("Player2", ColorType.ORANGE));

        assertThrows(IllegalStateException.class,
                () -> orderPath.placeTotem(new Totem("Player3", ColorType.CYAN)));
    }

    // =============================
    // FREE CELL MANAGEMENT
    // =============================

    @Test
    void getFirstFreeIndex_returnsFirstAvailableIndex() {
        OrderPath orderPath = new OrderPath(3);

        assertEquals(0, orderPath.getFirstFreeIndex());

        orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));

        assertEquals(1, orderPath.getFirstFreeIndex());
    }

    @Test
    void getFirstFreeIndex_whenFull_throwsException() {
        OrderPath orderPath = new OrderPath(2);

        orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));
        orderPath.placeTotem(new Totem("Player2", ColorType.ORANGE));

        assertThrows(IllegalStateException.class, orderPath::getFirstFreeIndex);
    }

    // =============================
    // LAST INDEX
    // =============================

    @Test
    void isLastIndex_returnsTrueOnlyForLastCell() {
        OrderPath orderPath = new OrderPath(3);

        assertFalse(orderPath.isLastIndex(0));
        assertFalse(orderPath.isLastIndex(1));
        assertTrue(orderPath.isLastIndex(2));
    }

    // =============================
    // CLEAR
    // =============================

    @Test
    void clear_removesAllTotems() {
        OrderPath orderPath = new OrderPath(3);

        orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));
        orderPath.placeTotem(new Totem("Player2", ColorType.ORANGE));

        orderPath.clear();

        for (int i = 0; i < orderPath.getNumOfCells(); i++) {
            assertTrue(orderPath.getOrderPathCell(i).isFree());
            assertNull(orderPath.getOrderPathCell(i).getTotem());
        }
    }
}
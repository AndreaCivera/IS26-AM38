package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderPathTest {
    @Test
    void placeTotem_whenFull_throwsException(){
        OrderPath orderPath = new OrderPath(2);

        orderPath.placeTotem(new Totem("Player1", ColorType.YELLOW));
        orderPath.placeTotem(new Totem("Player2", ColorType.ORANGE));

        assertThrows(IllegalStateException.class, () -> orderPath.placeTotem(new Totem("Player3", ColorType.CYAN)));
    }
}

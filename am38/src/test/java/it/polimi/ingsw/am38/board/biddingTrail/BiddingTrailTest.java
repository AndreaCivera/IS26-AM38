package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.NoValidPositionException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BiddingTrailTest {
    private BiddingTrail biddingTrail;
    private Totem yellowTotem;
    private Totem orangeTotem;
    private Totem cyanTotem;

    @BeforeEach
    void setup() {
        biddingTrail = new BiddingTrail();
        yellowTotem = new Totem("YellowPlayer", ColorType.YELLOW);
        orangeTotem = new Totem("OrangePlayer", ColorType.ORANGE);
        cyanTotem = new Totem("CyanPlayer", ColorType.CYAN);
    }

    @Test
    void init_twoPlayers_createsOnlyBaseSet(){
        GameConfiguration configuration = new GameConfiguration(2, 1, "test");
        biddingTrail.init(configuration);

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(4, cells.size());

        assertEquals(1, cells.get(0).getAction().getPosition());
        assertEquals(2, cells.get(1).getAction().getPosition());
        assertEquals(4, cells.get(2).getAction().getPosition());
        assertEquals(5, cells.get(3).getAction().getPosition());
    }

    @Test
    void init_fivePlayers_addsFoodCell(){
        GameConfiguration configuration = new GameConfiguration(5, 1, "test");
        biddingTrail.init(configuration);

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(7, cells.size());

        BiddingCell foodCell = cells.stream()
                .filter(c-> c.getAction().getPosition() == 0)
                .findFirst()
                .orElseThrow();

        assertEquals(3, foodCell.getAction().getFoodGains().getValue());
        assertEquals(0, foodCell.getAction().getNumOfCardsFromBottomRow());
        assertEquals(0, foodCell.getAction().getNumOfCardsFromUpperRow());
    }

    @Test
    void placeTotem_onFreeCell_placesTotemCorrectly(){
        biddingTrail.init(new GameConfiguration(2, 1, "test"));

        biddingTrail.placeTotem(yellowTotem, 1);

        BiddingCell cell = biddingTrail.getBiddingCells().stream()
                .filter (c-> c.getAction().getPosition() == 1)
                .findFirst()
                .orElseThrow();

        assertEquals(yellowTotem, cell.getTotem());
        assertFalse(cell.isFree());
    }

    @Test
    void placeTotem_onOccupiedCell_throwsNoValidPositionException(){
        biddingTrail.init(new GameConfiguration(2, 1, "test"));

        biddingTrail.placeTotem(yellowTotem, 1);

        assertThrows(NoValidPositionException.class, () -> biddingTrail.placeTotem(orangeTotem, 1));
    }

    @Test
    void placeTotem_onInvalidPosition_throwsIllegalArgumentException(){
        biddingTrail.init(new GameConfiguration(2, 1, "test"));

        assertThrows(IllegalArgumentException.class, () -> biddingTrail.placeTotem(yellowTotem, 99));
    }

    @Test
    void getTotemsOrder_returnsTotemsOrderByCellPosition(){
        biddingTrail.init(new GameConfiguration(3, 1, "test"));

        biddingTrail.placeTotem(yellowTotem, 4);
        biddingTrail.placeTotem(orangeTotem, 1);
        biddingTrail.placeTotem(cyanTotem, 3);

        List<Totem> orderedTotems  = biddingTrail.getTotemsOrder();

        assertEquals(3, orderedTotems.size());
        assertEquals(orangeTotem, orderedTotems.get(0));
        assertEquals(cyanTotem, orderedTotems.get(1));
        assertEquals(yellowTotem, orderedTotems.get(2));
    }

    @Test
    void getAction_returnsCorrectActionForPlacedTotem(){
        biddingTrail.init(new GameConfiguration(3, 1, "test"));
        biddingTrail.placeTotem(yellowTotem, 4);

        Action action= biddingTrail.getAction(yellowTotem);

        assertEquals(4, action.getPosition());
        assertEquals(1, action.getNumOfCardsFromBottomRow());
        assertEquals(1, action.getNumOfCardsFromUpperRow());
        assertEquals(0, action.getFoodGains().getValue());
    }
    @Test
    void getAction_forFoodCellReturnsCorrectAction(){
        biddingTrail.init(new GameConfiguration(5, 1, "test"));
        biddingTrail.placeTotem(yellowTotem, 0);

        Action action= biddingTrail.getAction(yellowTotem);

        assertEquals(0, action.getPosition());
        assertEquals(3, action.getFoodGains().getValue());
        assertEquals(0, action.getNumOfCardsFromBottomRow());
        assertEquals(0, action.getNumOfCardsFromUpperRow());
    }

    @Test
    void placeTotemBackToOrderPath_placesTotemsInFirstFreeCells(){
        biddingTrail.init(new GameConfiguration(3, 1, "test"));

        int firstIndex = biddingTrail.placeTotemBackToOrderPath(yellowTotem);
        int secondIndex = biddingTrail.placeTotemBackToOrderPath(orangeTotem);

        OrderPath orderPath = biddingTrail.getOrderPath();

        assertEquals(0, firstIndex);
        assertEquals(1, secondIndex);
        assertEquals(yellowTotem, orderPath.getOrderPathCell(0).getTotem());
        assertEquals(orangeTotem, orderPath.getOrderPathCell(1).getTotem());
    }

    @Test
    void setForNextRound_clearsAllBiddingCells(){
        biddingTrail.init(new GameConfiguration(3, 1, "test"));

        biddingTrail.placeTotem(yellowTotem, 1);
        biddingTrail.placeTotem(orangeTotem, 3);

        biddingTrail.setForNextRound();

        for(BiddingCell cell: biddingTrail.getBiddingCells()){
            assertTrue(cell.isFree());
        }
    }

    @Test
    void setForNextRound_clearsAlsoOrderPath(){
        biddingTrail.init(new GameConfiguration(3, 1, "test"));

        biddingTrail.placeTotemBackToOrderPath(yellowTotem);
        biddingTrail.placeTotemBackToOrderPath(orangeTotem);

        biddingTrail.setForNextRound();

        OrderPath orderPath = biddingTrail.getOrderPath();

        for(int i=0; i<orderPath.getNumOfCells(); i++){
            assertNull(orderPath.getOrderPathCell(i).getTotem());
            assertTrue(orderPath.getOrderPathCell(i).isFree());
        }
    }
}

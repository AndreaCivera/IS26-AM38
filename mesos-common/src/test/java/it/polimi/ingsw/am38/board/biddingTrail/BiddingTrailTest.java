package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingCell;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BiddingTrailTest {

    private BiddingTrail biddingTrail;

    private Totem yellowTotem;
    private Totem orangeTotem;
    private Totem cyanTotem;
    private Totem greenTotem;
    private Totem blueTotem;

    private List<Totem> twoPlayersTotems;
    private List<Totem> threePlayersTotems;
    private List<Totem> fivePlayersTotems;

    @BeforeEach
    void setup() {
        biddingTrail = new BiddingTrail();

        yellowTotem = new Totem("YellowPlayer", ColorType.YELLOW);
        orangeTotem = new Totem("OrangePlayer", ColorType.ORANGE);
        cyanTotem = new Totem("CyanPlayer", ColorType.CYAN);
        greenTotem = new Totem("BlackPlayer", ColorType.BLACK);
        blueTotem = new Totem("CyanPlayer", ColorType.CYAN);

        twoPlayersTotems = List.of(yellowTotem, orangeTotem);
        threePlayersTotems = List.of(yellowTotem, orangeTotem, cyanTotem);
        fivePlayersTotems = List.of(yellowTotem, orangeTotem, cyanTotem, greenTotem, blueTotem);
    }

    // =============================
    // INIT
    // =============================

    @Test
    void init_twoPlayers_createsOnlyBaseSet() {
        GameConfiguration configuration =
                new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems);

        biddingTrail.init(configuration);

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(4, cells.size());

        assertEquals(1, cells.get(0).getAction().getPosition());
        assertEquals(2, cells.get(1).getAction().getPosition());
        assertEquals(4, cells.get(2).getAction().getPosition());
        assertEquals(5, cells.get(3).getAction().getPosition());
    }

    @Test
    void init_threePlayers_addsThreePlayerCell() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(5, cells.size());

        BiddingCell cellD = cells.stream()
                .filter(c -> c.getAction().getPosition() == 3)
                .findFirst()
                .orElseThrow();

        assertEquals(2, cellD.getAction().getNumOfCardsFromBottomRow());
        assertEquals(0, cellD.getAction().getNumOfCardsFromUpperRow());
        assertEquals(0, cellD.getAction().getFoodGains().getValue());
    }

    @Test
    void init_fourPlayers_addsFourPlayerCell() {
        biddingTrail.init(new GameConfiguration(4, BigInteger.ONE, "test",
                List.of(yellowTotem, orangeTotem, cyanTotem, greenTotem)));

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(6, cells.size());

        BiddingCell cellG = cells.stream()
                .filter(c -> c.getAction().getPosition() == 6)
                .findFirst()
                .orElseThrow();

        assertEquals(1, cellG.getAction().getNumOfCardsFromBottomRow());
        assertEquals(2, cellG.getAction().getNumOfCardsFromUpperRow());
        assertEquals(0, cellG.getAction().getFoodGains().getValue());
    }

    @Test
    void init_fivePlayers_addsFoodCell() {
        GameConfiguration configuration =
                new GameConfiguration(5, BigInteger.ONE, "test", fivePlayersTotems);

        biddingTrail.init(configuration);

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        assertEquals(7, cells.size());

        BiddingCell foodCell = cells.stream()
                .filter(c -> c.getAction().getPosition() == 0)
                .findFirst()
                .orElseThrow();

        assertEquals(3, foodCell.getAction().getFoodGains().getValue());
        assertEquals(0, foodCell.getAction().getNumOfCardsFromBottomRow());
        assertEquals(0, foodCell.getAction().getNumOfCardsFromUpperRow());
    }

    // =============================
    // PLACE TOTEM
    // =============================

    @Test
    void placeTotem_onFreeCell_placesTotemCorrectly() {
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);

        BiddingCell cell = biddingTrail.getBiddingCells().stream()
                .filter(c -> c.getAction().getPosition() == 1)
                .findFirst()
                .orElseThrow();

        assertEquals(yellowTotem, cell.getTotem());
        assertFalse(cell.isFree());
    }

    @Test
    void placeTotem_onOccupiedCell_throwsException() {
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);

        assertThrows(GameException.class,
                () -> biddingTrail.placeTotem(orangeTotem, 1));
    }

    @Test
    void placeTotem_onInvalidPosition_throwsNoValidPosition() {
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems));

        GameException exception = assertThrows(GameException.class,
                () -> biddingTrail.placeTotem(yellowTotem, 99));

        assertEquals(ErrorType.NO_VALID_POSITION, exception.getErrorType());
    }

    @Test
    void placeTotem_sameTotemTwice_shouldNotBeAllowed() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);

        assertThrows(GameException.class,
                () -> biddingTrail.placeTotem(yellowTotem, 3));
    }

    // =============================
    // ORDER
    // =============================

    @Test
    void getTotemsOrder_returnsSortedTotems() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 4);
        biddingTrail.placeTotem(orangeTotem, 1);
        biddingTrail.placeTotem(cyanTotem, 3);

        List<Totem> orderedTotems = biddingTrail.getTotemsOrder();

        assertEquals(3, orderedTotems.size());
        assertEquals(orangeTotem, orderedTotems.get(0));
        assertEquals(cyanTotem, orderedTotems.get(1));
        assertEquals(yellowTotem, orderedTotems.get(2));
    }

    // =============================
    // GET ACTION
    // =============================

    @Test
    void getAction_returnsCorrectAction() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 4);

        Action action = biddingTrail.getAction(yellowTotem);

        assertEquals(4, action.getPosition());
        assertEquals(1, action.getNumOfCardsFromBottomRow());
        assertEquals(1, action.getNumOfCardsFromUpperRow());
        assertEquals(0, action.getFoodGains().getValue());
    }

    @Test
    void getAction_forFoodCell() {
        biddingTrail.init(new GameConfiguration(5, BigInteger.ONE, "test", fivePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 0);

        Action action = biddingTrail.getAction(yellowTotem);

        assertEquals(0, action.getPosition());
        assertEquals(3, action.getFoodGains().getValue());
        assertEquals(0, action.getNumOfCardsFromBottomRow());
        assertEquals(0, action.getNumOfCardsFromUpperRow());
    }

    @Test
    void getAction_withTotemNotPlaced_throwsException() {
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems));

        assertThrows(IllegalArgumentException.class,
                () -> biddingTrail.getAction(yellowTotem));
    }

    // =============================
    // ORDER PATH
    // =============================

    @Test
    void placeTotemBackToOrderPath_placesCorrectly() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        int firstIndex = biddingTrail.placeTotemBackToOrderPath(yellowTotem);
        int secondIndex = biddingTrail.placeTotemBackToOrderPath(orangeTotem);

        OrderPath orderPath = biddingTrail.getOrderPath();

        assertEquals(0, firstIndex);
        assertEquals(1, secondIndex);
        assertEquals(yellowTotem, orderPath.getOrderPathCell(0).getTotem());
        assertEquals(orangeTotem, orderPath.getOrderPathCell(1).getTotem());
    }

    @Test
    void placeTotemBackToOrderPath_withoutInit_throwsException() {
        assertThrows(IllegalStateException.class,
                () -> biddingTrail.placeTotemBackToOrderPath(yellowTotem));
    }

    // =============================
    // RESET ROUND
    // =============================

    @Test
    void setForNextRound_clearsBiddingCells() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);
        biddingTrail.placeTotem(orangeTotem, 3);

        biddingTrail.setForNextRound();

        for (BiddingCell cell : biddingTrail.getBiddingCells()) {
            assertTrue(cell.isFree());
        }
    }

    @Test
    void setForNextRound_clearsOrderPath() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotemBackToOrderPath(yellowTotem);
        biddingTrail.placeTotemBackToOrderPath(orangeTotem);

        biddingTrail.setForNextRound();

        OrderPath orderPath = biddingTrail.getOrderPath();

        for (int i = 0; i < orderPath.getNumOfCells(); i++) {
            assertNull(orderPath.getOrderPathCell(i).getTotem());
            assertTrue(orderPath.getOrderPathCell(i).isFree());
        }
    }

    @Test
    void playerDisconnected_removesOnlyDisconnectedTotem() {
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "test", threePlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);
        biddingTrail.placeTotem(orangeTotem, 3);
        biddingTrail.placeTotem(cyanTotem, 4);

        biddingTrail.playerDisconnected(orangeTotem);

        List<BiddingCell> cells = biddingTrail.getBiddingCells();

        BiddingCell yellowCell = cells.stream()
                .filter(c -> c.getAction().getPosition() == 1)
                .findFirst()
                .orElseThrow();

        BiddingCell orangeCell = cells.stream()
                .filter(c -> c.getAction().getPosition() == 3)
                .findFirst()
                .orElseThrow();

        BiddingCell cyanCell = cells.stream()
                .filter(c -> c.getAction().getPosition() == 4)
                .findFirst()
                .orElseThrow();

        assertEquals(yellowTotem, yellowCell.getTotem());
        assertTrue(orangeCell.isFree());
        assertNull(orangeCell.getTotem());
        assertEquals(cyanTotem, cyanCell.getTotem());
    }

    @Test
    void playerDisconnected_withTotemNotPlaced_doesNothing() {
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "test", twoPlayersTotems));

        biddingTrail.placeTotem(yellowTotem, 1);

        assertDoesNotThrow(() -> biddingTrail.playerDisconnected(orangeTotem));

        BiddingCell yellowCell = biddingTrail.getBiddingCells().stream()
                .filter(c -> c.getAction().getPosition() == 1)
                .findFirst()
                .orElseThrow();

        assertEquals(yellowTotem, yellowCell.getTotem());
    }
}
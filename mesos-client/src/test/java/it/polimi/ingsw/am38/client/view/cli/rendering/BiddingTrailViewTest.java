package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.DTO.BiddingCellDTO;
import it.polimi.ingsw.am38.DTO.DTOMapper;
import it.polimi.ingsw.am38.client.network.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BiddingTrailViewTest {

    @Test
    void printRendersExpectedCellsAndOrderForThreePlayers() {
        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE, "game1", null));

        List<BiddingCellDTO> cells = DTOMapper.getDTO(biddingTrail).biddingCells();
        assertEquals(5, cells.size(), "3-player trail must contain 5 cells");

        String output = captureStdout(() ->
                BiddingTrailView.print(DTOVirtualMapper.convertTo(DTOMapper.getDTO(biddingTrail)))
        );

        assertTrue(output.contains("Cell: B"), "3-player trail starts at cell B");
        assertTrue(output.contains("Cell: F"), "3-player trail includes cell F");
        assertFalse(output.contains("Cell: A"), "Cell A is exclusive to 5-player matches");
        assertFalse(output.contains("Cell: G"), "Cell G requires at least 4 players");
        assertTrue(output.indexOf("Cell: B") < output.indexOf("Cell: C"));
        assertTrue(output.indexOf("Cell: C") < output.indexOf("Cell: D"));
        assertTrue(output.indexOf("Cell: D") < output.indexOf("Cell: E"));
        assertTrue(output.indexOf("Cell: E") < output.indexOf("Cell: F"));
    }

    private static String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}

package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.DTO.DTOMapper;
import it.polimi.ingsw.am38.client.network.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewUpperRowTest {

    @Test
    void printOutputsUpperRowCardsWithSequentialIndices() {
        CardOnBoard cardOnBoard = new CardOnBoard();
        Totem t1 = new Totem("giocatore1", ColorType.ORANGE);
        Totem t2 = new Totem("giocatore2", ColorType.CYAN);
        cardOnBoard.init(new GameConfiguration(3, BigInteger.TWO, "game1", List.of(t1, t2)));

        VirtualCardOnBoard virtualBoard = DTOVirtualMapper.conventTo(DTOMapper.getDTO(cardOnBoard));
        int expectedUpperCards = virtualBoard.getVirtualUpperRow().getEvents().size()
                + virtualBoard.getVirtualUpperRow().getCharacters().size()
                + virtualBoard.getVirtualUpperRow().getBuildings().size();

        String output = captureStdout(() -> ViewUpperRow.print(virtualBoard));

        assertFalse(output.isBlank(), "Upper row rendering should produce output");
        assertTrue(output.contains("Characters:"), "Expected Characters section header");
        for (int i = 1; i <= expectedUpperCards; i++) {
            assertTrue(output.contains("[" + i + "]"), "Expected sequential index [" + i + "] in upper row output");
        }
        assertFalse(output.contains("[" + (expectedUpperCards + 1) + "]"),
                "Output should not contain indices past the upper row card count");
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

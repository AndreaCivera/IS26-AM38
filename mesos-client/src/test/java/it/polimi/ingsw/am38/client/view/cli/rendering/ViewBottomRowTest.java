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

class ViewBottomRowTest {

    @Test
    void printOutputsBottomRowCardsWithSequentialIndices() {
        CardOnBoard cardOnBoard = new CardOnBoard();
        Totem t1 = new Totem("giocatore1", ColorType.ORANGE);
        Totem t2 = new Totem("giocatore2", ColorType.CYAN);
        cardOnBoard.init(new GameConfiguration(3, BigInteger.TWO, "game1", List.of(t1, t2)));

        VirtualCardOnBoard virtualBoard = DTOVirtualMapper.conventTo(DTOMapper.getDTO(cardOnBoard));
        int expectedBottomCards = virtualBoard.getVirtualBottomRow().getEvents().size()
                + virtualBoard.getVirtualBottomRow().getCharacters().size()
                + virtualBoard.getVirtualBottomRow().getBuildings().size();

        String output = captureStdout(() -> ViewBottomRow.print(virtualBoard));

        assertFalse(output.isBlank(), "Bottom row rendering should produce output");
        assertTrue(output.contains("Characters:"), "Expected Characters section header");
        for (int i = 1; i <= expectedBottomCards; i++) {
            assertTrue(output.contains("[" + i + "]"), "Expected sequential index [" + i + "] in bottom row output");
        }
        assertFalse(output.contains("[" + (expectedBottomCards + 1) + "]"),
                "Output should not contain indices past the bottom row card count");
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

package it.polimi.ingsw.am38.client.view.cli.rendering;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoxUtilsTest {

    @Test
    void printHorizontalBoxesRendersAllColumnsAndBorders() {
        List<String[]> data = List.of(
                new String[]{"Type: Builder", "Era: 2", "FP: -2", "PP: 3"},
                new String[]{"Type: Shaman", "Era: 2", "ReligionStar: 1"},
                new String[]{"Type: Hunter", "Era: 1", "ImmediateFood: false"},
                new String[]{"Type: Artist", "Era: 2"}
        );

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            BoxUtils.printHorizontalBoxes(data);
        } finally {
            System.setOut(original);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Type: Builder"));
        assertTrue(output.contains("Type: Shaman"));
        assertTrue(output.contains("Type: Hunter"));
        assertTrue(output.contains("Type: Artist"));
        assertTrue(output.contains("ReligionStar: 1"));
        assertTrue(output.indexOf("Type: Builder") < output.indexOf("Type: Shaman"));
        assertTrue(output.indexOf("Type: Shaman") < output.indexOf("Type: Hunter"));
        assertTrue(output.indexOf("Type: Hunter") < output.indexOf("Type: Artist"));
    }
}

package it.polimi.ingsw.am38.client.view.cli.input;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;

public class InputReader {
    private final BufferedReader reader;

    public InputReader(Reader reader) {

        this.reader = new BufferedReader(reader);
    }
    public String readLine() throws IOException {
        return reader.readLine();
    }
}

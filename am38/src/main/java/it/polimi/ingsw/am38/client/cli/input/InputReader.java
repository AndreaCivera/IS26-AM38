package it.polimi.ingsw.am38.client.cli.input;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class InputReader {
    private final BufferedReader reader;

    public InputReader(){
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }
    public String readLine() throws IOException {
        return reader.readLine();
    }
}

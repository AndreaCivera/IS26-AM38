package it.polimi.ingsw.am38.client.view.cli.input;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

/**
 * Reads text input from a generic {@link Reader}.
 * <p>
 * This class wraps the provided reader in a {@link BufferedReader} and exposes
 * a simple method to read one line of input at a time.
 * </p>
 */
public class InputReader {
    /**
     * Buffered reader used to read input lines.
     */
    private final BufferedReader reader;

    /**
     * Creates a new input reader using the given {@link Reader}.
     *
     * @param reader the reader from which input is read
     */
    public InputReader(Reader reader) {

        this.reader = new BufferedReader(reader);
    }

    /**
     * Reads a single line of text.
     *
     * @return the line read from the input, or {@code null} if the end of the stream has been reached
     * @throws IOException if an I/O error occurs while reading
     */
    public String readLine() throws IOException {
        return reader.readLine();
    }
}
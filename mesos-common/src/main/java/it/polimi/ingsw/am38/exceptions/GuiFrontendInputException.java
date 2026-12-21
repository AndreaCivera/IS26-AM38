package it.polimi.ingsw.am38.exceptions;

/**
 * Represents an exception caused by invalid input in the GUI frontend.
 *
 * <p>This exception is used to signal input validation errors or invalid commands
 * detected at the graphical user interface level.</p>
 */
public class GuiFrontendInputException extends RuntimeException {

    /**
     * Creates a new GUI frontend input exception with the specified message.
     *
     * @param message the message describing the invalid input error
     */
    public GuiFrontendInputException(String message) {
        super(message);
    }
}
package it.polimi.ingsw.am38.exceptions;

/**
 * Represents an exception thrown when a player does not have enough food points
 * to perform an action.
 *
 * <p>This exception is used to signal that an operation requiring food points cannot
 * be completed because the available amount is insufficient.</p>
 */
public class NotEnoughFoodException extends RuntimeException {

    /**
     * Creates a new not-enough-food exception with the specified message.
     *
     * @param message the message describing why the action cannot be performed
     */
    public NotEnoughFoodException(String message) {
        super(message);
    }
}
package it.polimi.ingsw.am38.model.board.playerHand;

/**
 * Abstract base class representing a currency element.
 * <p>
 * Subclasses must define the numeric value associated with the specific
 * type of currency.
 * </p>
 */
public abstract class Currency {

    /**
     * Returns the value of this currency.
     *
     * @return the numeric value of the currency
     */
    public abstract int getValue();
}
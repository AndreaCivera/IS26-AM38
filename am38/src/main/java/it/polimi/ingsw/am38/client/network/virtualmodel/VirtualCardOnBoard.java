package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the virtual set of cards currently associated with the board.
 *
 * <p>The board is divided into an upper row and a bottom row. This class also
 * stores the current era and a numeric card counter received from the server.</p>
 */
public class VirtualCardOnBoard {
    /**
     * The virtual upper row of cards.
     */
    private VirtualUpperRow virtualUpperRow;

    /**
     * The virtual bottom row of cards.
     */
    private VirtualBottomRow virtualBottomRow;

    /**
     * The current game era.
     */
    private Integer era;

    /**
     * The number of cards associated with the current board state.
     */
    private Integer numOfCard;

    /**
     * Creates a new virtual card board.
     *
     * @param virtualUpperRow the virtual upper row of cards
     * @param virtualBottomRow the virtual bottom row of cards
     * @param era the current game era
     * @param numOfCard the number of cards associated with the current board state
     */
    public VirtualCardOnBoard(
            VirtualUpperRow virtualUpperRow,
            VirtualBottomRow virtualBottomRow,
            Integer era,
            Integer numOfCard
    ) {
        this.virtualUpperRow = virtualUpperRow;
        this.virtualBottomRow = virtualBottomRow;
        this.era = era;
        this.numOfCard = numOfCard;
    }

    /**
     * Returns the virtual upper row of cards.
     *
     * @return the virtual upper row
     */
    public VirtualUpperRow getVirtualUpperRow() {
        return virtualUpperRow;
    }

    /**
     * Replaces the virtual upper row of cards.
     *
     * @param virtualUpperRow the new virtual upper row
     */
    public void setVirtualUpperRow(VirtualUpperRow virtualUpperRow) {
        this.virtualUpperRow = virtualUpperRow;
    }

    /**
     * Returns the virtual bottom row of cards.
     *
     * @return the virtual bottom row
     */
    public VirtualBottomRow getVirtualBottomRow() {
        return virtualBottomRow;
    }

    /**
     * Replaces the virtual bottom row of cards.
     *
     * @param virtualBottomRow the new virtual bottom row
     */
    public void setVirtualBottomRow(VirtualBottomRow virtualBottomRow) {
        this.virtualBottomRow = virtualBottomRow;
    }

    /**
     * Returns the current game era.
     *
     * @return the current era
     */
    public Integer getEra() {
        return era;
    }

    /**
     * Sets the current game era.
     *
     * @param era the new game era
     */
    public void setEra(Integer era) {
        this.era = era;
    }

    /**
     * Returns the number of cards associated with the current board state.
     *
     * @return the card counter value
     */
    public Integer getNumOfCard() {
        return numOfCard;
    }

    /**
     * Removes the specified card from the board.
     *
     * <p>The method first tries to remove the card from the upper row and then from
     * the bottom row. If the card is found and removed, the card counter is decreased
     * when it is greater than zero.</p>
     *
     * @param cardId the identifier of the card to remove
     * @throws IllegalArgumentException if the card is not found in either row
     */
    public void removeCard(CardId cardId) {
        boolean removed = false;

        if (virtualUpperRow != null && virtualUpperRow.removeCard(cardId)) {
            removed = true;
        } else if (virtualBottomRow != null && virtualBottomRow.removeCard(cardId)) {
            removed = true;
        }

        if (!removed) {
            throw new IllegalArgumentException("Card not found: " + cardId);
        }

        if (numOfCard != null && numOfCard > 0) {
            numOfCard--;
        }
    }
}
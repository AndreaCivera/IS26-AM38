package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the virtual set of cards currently available on the board.
 * <p>
 * The board is divided into an upper row and a bottom row. This class also
 * stores the current era and the total number of cards still available on the
 * board.
 */
public class VirtualCardOnBoard {
    /**
     * Virtual upper row of cards.
     */
    private VirtualUpperRow virtualUpperRow;

    /**
     * Virtual bottom row of cards.
     */
    private VirtualBottomRow virtualBottomRow;

    /**
     * Current game era.
     */
    private Integer era;

    /**
     * Number of cards currently available on the board.
     */
    private Integer numOfCard;

    /**
     * Creates a new virtual card board.
     *
     * @param virtualUpperRow the virtual upper row of cards
     * @param virtualBottomRow the virtual bottom row of cards
     * @param era the current game era
     * @param numOfCard the number of cards currently available on the board
     */
    public VirtualCardOnBoard(VirtualUpperRow virtualUpperRow, VirtualBottomRow virtualBottomRow, Integer era, Integer numOfCard) {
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
     * Sets the virtual upper row of cards.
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
     * Sets the virtual bottom row of cards.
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
     * Returns the number of cards currently available on the board.
     *
     * @return the number of cards on the board
     */
    public Integer getNumOfCard() {
        return numOfCard;
    }

    /**
     * Removes a card from the board.
     * <p>
     * The method first tries to remove the card from the upper row, then from
     * the bottom row. If the card is found and removed, the total number of cards
     * is decreased when possible.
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
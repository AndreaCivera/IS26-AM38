package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

public class VirtualCardOnBoard {
    private VirtualUpperRow virtualUpperRow;
    private VirtualBottomRow virtualBottomRow;
    private Integer era;
    private Integer numOfCard;

    public VirtualCardOnBoard(VirtualUpperRow virtualUpperRow, VirtualBottomRow virtualBottomRow, Integer era, Integer numOfCard) {
        this.virtualUpperRow = virtualUpperRow;
        this.virtualBottomRow = virtualBottomRow;
        this.era = era;
        this.numOfCard = numOfCard;
    }


    public VirtualUpperRow getVirtualUpperRow() {
        return virtualUpperRow;
    }

    public void setVirtualUpperRow(VirtualUpperRow virtualUpperRow) {
        this.virtualUpperRow = virtualUpperRow;
    }

    public VirtualBottomRow getVirtualBottomRow() {
        return virtualBottomRow;
    }

    public void setVirtualBottomRow(VirtualBottomRow virtualBottomRow) {
        this.virtualBottomRow = virtualBottomRow;
    }

    public Integer getEra() {
        return era;
    }

    public void setEra(Integer era) {
        this.era = era;
    }

    public Integer getNumOfCard() {
        return numOfCard;
    }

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

    public void setNumOfCard(Integer numOfCard) {
        this.numOfCard = numOfCard;
    }
}

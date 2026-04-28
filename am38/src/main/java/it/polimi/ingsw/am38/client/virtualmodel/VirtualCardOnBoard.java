package it.polimi.ingsw.am38.client.virtualmodel;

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

    public void setNumOfCard(Integer numOfCard) {
        this.numOfCard = numOfCard;
    }
}

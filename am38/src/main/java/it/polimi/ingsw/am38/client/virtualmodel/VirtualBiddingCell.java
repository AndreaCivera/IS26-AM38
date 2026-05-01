package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

public class VirtualBiddingCell {
    private Integer position;
    private Integer numOfCardsFromUpperRow;
    private Integer numOfCardFromBottomRow;
    private Integer foodGains;
    private VirtualTotem totem;

    // Costruttore
    public VirtualBiddingCell(Integer position,
                              Integer numOfCardsFromUpperRow,
                              Integer numOfCardFromBottomRow,
                              Integer foodGains,
                              VirtualTotem totem) {
        this.position = position;
        this.numOfCardsFromUpperRow = numOfCardsFromUpperRow;
        this.numOfCardFromBottomRow = numOfCardFromBottomRow;
        this.foodGains = foodGains;
        this.totem = totem;
    }

    // Getter
    public Integer getPosition() {
        return position;
    }

    public Integer getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRow;
    }

    public Integer getNumOfCardFromBottomRow() {
        return numOfCardFromBottomRow;
    }

    public Integer getFoodGains() {
        return foodGains;
    }

    public VirtualTotem getTotem() {
        return totem;
    }

    // Setter
    public void setPosition(Integer position) {
        this.position = position;
    }

    public void setNumOfCardsFromUpperRow(Integer numOfCardsFromUpperRow) {
        this.numOfCardsFromUpperRow = numOfCardsFromUpperRow;
    }

    public void setNumOfCardFromBottomRow(Integer numOfCardFromBottomRow) {
        this.numOfCardFromBottomRow = numOfCardFromBottomRow;
    }

    public void setFoodGains(Integer foodGains) {
        this.foodGains = foodGains;
    }

    public void setTotem(VirtualTotem totem) {
        this.totem = totem;
    }
}
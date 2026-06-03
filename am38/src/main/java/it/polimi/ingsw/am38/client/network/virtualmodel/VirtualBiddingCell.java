package it.polimi.ingsw.am38.client.network.virtualmodel;

public class VirtualBiddingCell {
    private Integer position;
    private final Integer numOfCardsFromUpperRow;
    private final Integer numOfCardFromBottomRow;
    private final Integer foodGains;
    private VirtualTotem totem;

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

    public void setTotem(VirtualTotem totem) {
        this.totem = totem;
    }
}
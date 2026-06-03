package it.polimi.ingsw.am38.client.network.virtualmodel;

public class VirtualModifierTable {
    private Boolean extraCard;
    private Integer builderDiscount;
    private Integer shamanStars;

    public VirtualModifierTable(
            Boolean extraCard,
            Integer builderDiscount,
            Integer shamanStars
    ) {
        this.extraCard = extraCard;
        this.builderDiscount = builderDiscount;
        this.shamanStars = shamanStars;
    }

    public Boolean getExtraCard() {
        return extraCard;
    }

    public Integer getBuilderDiscount() {
        return builderDiscount;
    }

    public Integer getShamanStars() {
        return shamanStars;
    }

    public void setShamanStars(Integer shamanStars) {
        this.shamanStars = shamanStars;
    }

    public void setBuilderDiscount(Integer builderDiscount) {
        this.builderDiscount = builderDiscount;
    }

    public void setExtraCard(Boolean extraCard) {
        this.extraCard = extraCard;
    }
}

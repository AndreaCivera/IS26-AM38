package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.ModifierTable;

public class VirtualModifierTable {
    private final Boolean extraCard;
    private final Integer builderDiscount;
    private final Integer shamanStars;

    public VirtualModifierTable(
            Boolean extraCard,
            Integer builderDiscount,
            Integer shamanStars
    ) {
        this.extraCard = extraCard;
        this.builderDiscount = builderDiscount;
        this.shamanStars = shamanStars;
    }

    public static VirtualModifierTable fromModifierTable(ModifierTable table) {

        return new VirtualModifierTable(
                table.get(ModifierKey.EXTRACARD),
                table.get(ModifierKey.BUILDERDISCOUNT),
                table.get(ModifierKey.SHAMANSTARS)
        );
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

}

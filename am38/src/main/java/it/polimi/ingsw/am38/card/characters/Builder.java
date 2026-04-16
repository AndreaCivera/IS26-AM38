package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.Map;

public class Builder extends Characters {
    private final FoodPoint buildingDiscountPoints;
    private final PrestigePoint prestigePointBonus;

    public Builder(Integer era, FoodPoint buildingDiscountPoints, PrestigePoint prestigePointBonus, CardId cardId) {
        super(era, cardId);
        this.buildingDiscountPoints = buildingDiscountPoints;
        this.prestigePointBonus = prestigePointBonus;
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("CharacterType", CharacterType.BUILDER);
        attributes.put("buildingDiscountPoints",buildingDiscountPoints.getValue());
        attributes.put("prestigePointBonus",prestigePointBonus.getValue());

        return attributes;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();
        ModifierTable modifierTable = playerHand.getModifierTable();

        scoringTable.incrementCharacters(CharacterType.BUILDER);

        Integer current = modifierTable.get(ModifierKey.BUILDERDISCOUNT);
        modifierTable.put(ModifierKey.BUILDERDISCOUNT, current + buildingDiscountPoints.getValue());

        PrestigePoint temp = modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS);
        temp.add(prestigePointBonus);
        modifierTable.put(ModifierKey.BUILDERSENDGAMEBONUS, temp);

        scoringTable.addPrestigePoints(prestigePointBonus);
    }
}

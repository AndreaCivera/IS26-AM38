package it.polimi.ingsw.am38.card.charactercard;
import it.polimi.ingsw.am38.board.*;

import java.util.Map;

public class Hunter extends CharacterCard {

    private final boolean immediateFoodGain;

    public Hunter(Integer era, boolean immediateFoodGain) {
        super(era);
        this.immediateFoodGain = immediateFoodGain;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.HUNTER);

        if (immediateFoodGain) {
            scoringTable.addFoodPoints(new FoodPoint(1));
        }
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Character", "Hunter");
        attributes.put("immediateFoodGain",immediateFoodGain);

        return attributes;
    }
}

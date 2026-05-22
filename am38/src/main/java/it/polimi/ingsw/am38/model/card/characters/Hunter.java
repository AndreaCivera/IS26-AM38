package it.polimi.ingsw.am38.model.card.characters;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.Map;

public class Hunter extends Characters {

    private final boolean immediateFoodGain;

    public Hunter(Integer era, boolean immediateFoodGain, CardId cardId) {
        super(era, cardId);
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

        attributes.put("CharacterType", CharacterType.HUNTER);
        attributes.put("immediateFoodGain",immediateFoodGain);

        return attributes;
    }
}

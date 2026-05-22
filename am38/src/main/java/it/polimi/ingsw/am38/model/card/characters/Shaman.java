package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.Map;

public class Shaman extends Characters {
    private final int religionStar;

    public Shaman(Integer era, int religionStar, CardId cardId) {
        super(era, cardId);
        this.religionStar = religionStar;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();
        ModifierTable modifierTable = playerHand.getModifierTable();

        scoringTable.incrementCharacters(CharacterType.SHAMAN);

        Integer currentStars = modifierTable.get(ModifierKey.SHAMANSTARS);
        modifierTable.put(ModifierKey.SHAMANSTARS, currentStars + religionStar);
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("CharacterType", CharacterType.SHAMAN);
        attributes.put("religionStar", religionStar);

        return attributes;
    }
}

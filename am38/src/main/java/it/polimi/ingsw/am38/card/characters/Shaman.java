package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;

import java.util.Map;

public class Shaman extends Character {
    private final int religionStar;

    public Shaman(Integer era, int religionStar) {
        super(era);
        this.religionStar = religionStar;
    }

    public int getReligionStar() {
        return religionStar;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.SHAMAN);
        scoringTable.addShamanStars(religionStar);
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Character", "Shaman");
        attributes.put("religionStar", religionStar);

        return attributes;
    }
}

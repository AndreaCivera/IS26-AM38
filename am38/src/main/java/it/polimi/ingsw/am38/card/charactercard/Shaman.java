package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

import java.util.Map;

public class Shaman extends CharacterCard {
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

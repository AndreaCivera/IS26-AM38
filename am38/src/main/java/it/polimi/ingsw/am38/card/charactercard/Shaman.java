package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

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
    public String showType() {
        return "Shaman";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.SHAMAN);
        scoringTable.addShamanStars(religionStar);
    }
}

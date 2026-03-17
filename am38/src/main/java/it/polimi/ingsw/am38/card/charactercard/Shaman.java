package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Shaman extends CharacterCard {
    private final int stars;


    public Shaman(int era, int prestigePoints, int stars) {
        super(era, prestigePoints);

        this.stars = stars;
    }

    public Shaman() {
        super();
        this.stars = 0;
    }

        @Override
    public String showType() {
        return "Shaman";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(showType());
        scoringTable.addShamanStars(stars);
    }
}

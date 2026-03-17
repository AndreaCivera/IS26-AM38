package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Picker extends CharacterCard{
    public Picker(int era, int prestigePoints) {
        super(era, prestigePoints);
    }

    public Picker() {
        super();
    }

    @Override
    public String showType() {
        return "Picker";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(showType());
    }
}

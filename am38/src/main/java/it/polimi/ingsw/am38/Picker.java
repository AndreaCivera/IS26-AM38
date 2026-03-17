package it.polimi.ingsw.am38;

public class Picker extends CharacterCard{

    public Picker(int era, int prestigePoints) {
        super(era, prestigePoints);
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

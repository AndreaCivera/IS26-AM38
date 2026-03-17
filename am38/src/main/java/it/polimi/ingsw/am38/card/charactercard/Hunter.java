package it.polimi.ingsw.am38.card.charactercard;

public class Hunter extends CharacterCard {
    private final int immediateFoodGain;

    public Hunter(int era, int prestigePoints, int immediateFoodGain) {
        super(era, prestigePoints);

        if (immediateFoodGain < 0) {
            throw new IllegalArgumentException("Immediate food gain cannot be negative.");
        }

        this.immediateFoodGain = immediateFoodGain;
    }
    public int getImmediateFoodGain() {
        return immediateFoodGain;
    }

    @Override
    public String showType() {
        return "Hunter";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(showType());

        if (immediateFoodGain > 0) {
            scoringTable.setFoodPoints(immediateFoodGain);
        }
    }
}

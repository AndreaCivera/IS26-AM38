package it.polimi.ingsw.am38.card.charactercard;
import it.polimi.ingsw.am38.board.*;

public class Hunter extends CharacterCard {

    private final boolean immediateFoodGain;

    public Hunter(Integer era, boolean immediateFoodGain) {
        super(era);
        this.immediateFoodGain = immediateFoodGain;
    }

    @Override
    public String showType() {
        return "Hunter";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.HUNTER);

        if (immediateFoodGain) {
            scoringTable.addFoodPoints(new FoodPoint(1));
        }
    }
}

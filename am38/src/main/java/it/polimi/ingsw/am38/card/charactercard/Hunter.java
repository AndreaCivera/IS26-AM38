package it.polimi.ingsw.am38.card.charactercard;
import it.polimi.ingsw.am38.board.*;

public class Hunter extends CharacterCard {
    private final boolean immediateFoodGain;

    public Hunter(int era, int prestigePoints, boolean immediateFoodGain) {
        super(era, prestigePoints);

        this.immediateFoodGain = immediateFoodGain;
    }

    public Hunter() {
        super();
        this.immediateFoodGain = false;
    }

    @Override
    public String showType() {
        return "Hunter";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(showType());

        if (immediateFoodGain == true) {
            scoringTable.addFoodPoints(new FoodPoint(1));
        }
    }
}

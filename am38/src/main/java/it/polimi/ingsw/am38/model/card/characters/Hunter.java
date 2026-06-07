package it.polimi.ingsw.am38.model.card.characters;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Hunter character card.
 * <p>
 * When drawn, this card increases the Hunter counter and may immediately
 * grant one food point depending on its configuration.
 */
public class Hunter extends Characters {

    private final boolean immediateFoodGain;

    /**
     * Returns whether this Hunter card grants an immediate food point when drawn.
     *
     * @return {@code true} if a food point is granted immediately, otherwise {@code false}
     */
    public boolean isImmediateFoodGain() {
        return immediateFoodGain;
    }

    /**
     * Creates a new Hunter character card.
     *
     * @param era the era in which the card belongs
     * @param immediateFoodGain whether the card grants an immediate food point
     * @param cardId the identifier of the card
     */
    public Hunter(Integer era, boolean immediateFoodGain, CardId cardId) {
        super(era, cardId);
        this.immediateFoodGain = immediateFoodGain;
    }

    /**
     * Applies the Hunter effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose scoring table is updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.HUNTER);

        if (immediateFoodGain) {
            scoringTable.addFoodPoints(new FoodPoint(1));
        }
    }
}

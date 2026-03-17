package it.polimi.ingsw.am38;

public abstract class CharacterCard extends Card {
    protected CharacterCard(int era, int prestigePoints) {
        super(era, prestigePoints);
    }
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        // no-op
    }
    @Override
    public void onRoundEnd(PlayerHand playerHand) {
        // no-op
    }
    @Override
    public void onEvent(EventCard eventCard, PlayerHand playerHand) {
        // no-op
    }
    @Override
    public void onGameEnd(PlayerHand playerHand) {
        // no-op
    }
}

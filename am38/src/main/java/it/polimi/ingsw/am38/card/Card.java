package it.polimi.ingsw.am38.card;
import it.polimi.ingsw.am38.board.*;

public abstract class Card {
    private final int era;
    private final int prestigePoints;

    public Card(int era, int prestigePoints) {
        this.era = era;
        this.prestigePoints = prestigePoints;
    }

    public Card() {
        this.era = 0;
        this.prestigePoints = 0;
    }

        public int getEra() {
        return era;
    }
    public int getPrestigePoints() {
        return prestigePoints;
    }
    public abstract String showType();
    public abstract void onDrawFromCardOnBoard(PlayerHand playerHand);
    public abstract void onRoundEnd(PlayerHand playerHand);
    public abstract void onEvent(EventCard eventCard, PlayerHand playerHand);
    public abstract void onGameEnd(PlayerHand playerHand);
}

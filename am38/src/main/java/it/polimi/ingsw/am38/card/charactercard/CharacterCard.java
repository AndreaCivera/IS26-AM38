package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.Card;

public abstract class CharacterCard extends Card {

    public CharacterCard(int era, int prestigePoints) {
        super(era, prestigePoints);
    }

    public CharacterCard() {
        super();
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

    public static class Inventor extends CharacterCard{
        private final String inventionSymbol;

        public Inventor(int era, int prestigePoints, String inventionSymbol) {
            super(era, prestigePoints);
            this.inventionSymbol = inventionSymbol;
        }

        public String getInventionSymbol() {
            return inventionSymbol;
        }

        @Override
        public String showType() {
            return "Inventor";
        }

        @Override
        public void onDrawFromCardOnBoard(PlayerHand playerHand) {
            ScoringTable scoringTable = playerHand.getScoringTable();

            scoringTable.incrementCharacters(showType());
            scoringTable.incrementInventions(inventionSymbol);
        }
    }

    public static class Picker extends CharacterCard{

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
}

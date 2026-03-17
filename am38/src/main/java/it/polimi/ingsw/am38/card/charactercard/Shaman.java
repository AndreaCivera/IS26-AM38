package it.polimi.ingsw.am38.card.charactercard;

public class Shaman extends CharacterCard {
    private final int stars;

    public Shaman(int era, int prestigePoints, int stars) {
        super(era, prestigePoints);

        if (stars < 1 || stars > 3) {
            throw new IllegalArgumentException("Shaman stars must be between 1 and 3.");
        }

        this.stars = stars;
    }

    public int getStars() {
        return stars;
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

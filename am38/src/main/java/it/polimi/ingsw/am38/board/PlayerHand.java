package it.polimi.ingsw.am38.board;
import java.util.List;
import it.polimi.ingsw.am38.card.charactercard.CharacterCard;

public class PlayerHand{

    Totem totemId;
    ScoringTable scoringTable;
    List<CharacterCard> characterCards;
    List<BuildingCard> buildingCards;

    public PlayerHand(int totemId, ScoringTable scoringTable) {
        this.totemId = new Totem(totemId);
        this.scoringTable = scoringTable;
    }

    public Totem getTotem(){
        return totemId;
    }

    public void addCharacterCard(CharacterCard card){
        characterCards.add(card);
    }

    public void addBuildingCard(BuildingCard card){
        buildingCards.add(card);
    }

    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    public void setColor(String color) {
        totemId.setColor(color);
    }
}
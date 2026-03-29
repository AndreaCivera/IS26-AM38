package it.polimi.ingsw.am38.board.playerHand;
import java.util.List;

import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Builder;
import it.polimi.ingsw.am38.card.characters.Character;

public class PlayerHand{

    Totem totemId;
    ScoringTable scoringTable;
    List<Character> charactersCards;
    List<Building> buildingCards;

    public PlayerHand(int totemId, ScoringTable scoringTable) {
        this.totemId = new Totem(totemId, this);
        this.scoringTable = scoringTable;
    }

    public Totem getTotem(){
        return totemId;
    }

    public void addCharacterCard(Character card){

        charactersCards.add(card);

    }

    public void addBuildingCard(Building building){ buildingCards.add(building); }

    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    public void setColor(String color) {
        totemId.setColor(color);
    }

    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

}
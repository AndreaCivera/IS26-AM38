package it.polimi.ingsw.am38.board.playerHand;
import java.util.List;

import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Builder;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public class PlayerHand implements IInitListener {

    Totem totemId;
    ScoringTable scoringTable;
    List<Character> charactersCards;
    List<Building> buildingCards;

    public PlayerHand(int totemId) {
        this.totemId = new Totem(totemId, this);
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

    @Override
    public void init(GameConfiguration gameConfiguration) {
        this.scoringTable = new ScoringTable();
    }

    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

}
package it.polimi.ingsw.am38.board.playerHand;
import java.util.List;

import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public class PlayerHand implements IInitListener {

    Totem totemId;
    ScoringTable scoringTable;
    List<Character> characters;

    public PlayerHand(int totemId) {
        this.totemId = new Totem(totemId, this);
    }

    public Totem getTotem(){
        return totemId;
    }

    public void addCharacterCard(Character card){
        characters.add(card);
    }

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
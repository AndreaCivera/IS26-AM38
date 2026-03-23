package it.polimi.ingsw.am38.board.playerHand;
import java.util.List;

import it.polimi.ingsw.am38.card.characters.Character;

public class PlayerHand{

    Totem totemId;
    ScoringTable scoringTable;
    List<Character> characters;
    ModifierTable modifierTable;

    public PlayerHand(int totemId, ScoringTable scoringTable) {
        this.totemId = new Totem(totemId, this);
        this.scoringTable = scoringTable;
        this.modifierTable = new ModifierTable();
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

    public ModifierTable getModifierTable() {
        return modifierTable;
    }
}
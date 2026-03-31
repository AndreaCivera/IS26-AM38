package it.polimi.ingsw.am38.board.playerHand;
import java.util.List;
import java.util.Random;

import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Builder;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public class PlayerHand implements IInitListener {

    Totem totemId;
    ScoringTable scoringTable;

    public PlayerHand() {
    }

    public Totem getTotem(){
        return totemId;
    }

    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    public void setColor(String color) {
        totemId.setColor(color);
    }

    @Override
    public void init(GameConfiguration gameConfiguration) {
        Random random = new Random(gameConfiguration.getGameId());
        this.totemId = new Totem(random.nextInt());

        this.scoringTable = new ScoringTable();
    }

    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

}
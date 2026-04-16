package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;

public class BaseCharactersTest {
    protected PlayerHand playerHand;
    protected ScoringTable scoringTable;
    protected ModifierTable modifierTable;

    @BeforeEach
    public void setUp() {
        playerHand = new PlayerHand(new Totem("TonyPitony", ColorType.BLACK));
        scoringTable = playerHand.getScoringTable();
        modifierTable = playerHand.getModifierTable();
    }
}

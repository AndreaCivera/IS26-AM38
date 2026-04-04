package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import org.junit.jupiter.api.BeforeEach;

public class BaseCharacterTest {
    protected PlayerHand playerHand;
    protected ScoringTable scoringTable;
    protected ModifierTable modifierTable;

    @BeforeEach
    public void setUp() {
        playerHand = new PlayerHand(1);
        playerHand.init(null);
        scoringTable = playerHand.getScoringTable();
        modifierTable = playerHand.getModifierTable();
    }
}

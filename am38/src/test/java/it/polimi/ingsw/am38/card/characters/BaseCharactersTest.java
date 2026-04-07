package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;

public class BaseCharactersTest {
    protected PlayerHand playerHand;
    protected ScoringTable scoringTable;
    protected ModifierTable modifierTable;

    @BeforeEach
    public void setUp() {
        GameConfiguration gameConfiguration = new GameConfiguration(2, 104,"marco puzza");
        playerHand = new PlayerHand();
        playerHand.init(gameConfiguration);
        scoringTable = playerHand.getScoringTable();
        modifierTable = playerHand.getModifierTable();
    }
}

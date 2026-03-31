package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class CharacterTest {
    public PlayerHand playerHand;
    public ScoringTable scoringTable;
    public ModifierTable modifierTable;

    @BeforeEach
    public void setUp() {
        playerHand = new PlayerHand(1);
        playerHand.init(null);
        scoringTable = playerHand.getScoringTable();
        modifierTable = playerHand.getModifierTable();
    }

}
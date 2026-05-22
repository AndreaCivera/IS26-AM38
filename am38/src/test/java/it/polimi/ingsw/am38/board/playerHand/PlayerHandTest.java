package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerHandTest {

    private PlayerHand playerHand;
    private Totem totem;

    @BeforeEach
    void setUp() {
        totem = new Totem("player1", ColorType.ORANGE);
        playerHand = new PlayerHand(totem);
    }

    @Test
    void getTotem_shouldReturnTotem() {
        assertSame(totem, playerHand.getTotem());
    }

    @Test
    void getScoringTable_shouldReturnScoringTable() {
        assertNotNull(playerHand.getScoringTable());
    }

    @Test
    void getModifierTable_shouldReturnScoringTableModifierTable() {
        assertSame(
                playerHand.getScoringTable().getModifiers(),
                playerHand.getModifierTable()
        );
    }
}
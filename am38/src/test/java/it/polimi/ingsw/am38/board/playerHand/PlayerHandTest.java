package it.polimi.ingsw.am38.board.playerHand;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class PlayerHandTest {

    PlayerHand playerHand;


    @BeforeEach
    void setUp() {

        playerHand = new PlayerHand( new Totem("player1", ColorType.ORANGE) );

    }

    @Test
    void getTotem() {

        assertAll(
                ()-> assertEquals( "player1", playerHand.getTotem().getPlayerName() ),
                ()-> assertEquals( ColorType.ORANGE, playerHand.getTotem().getColor() )
        );

    }

    @Test
    void getScoringTable() {

        assertNotNull(playerHand.getScoringTable());

    }

    @Test
    void getModifierTable() {

        assertNotNull(playerHand.getModifierTable());

    }
}
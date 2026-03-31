package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {
    ScoringTable scoringTable =  new ScoringTable();

    PlayerHand playerHand = new PlayerHand(3,scoringTable);
}
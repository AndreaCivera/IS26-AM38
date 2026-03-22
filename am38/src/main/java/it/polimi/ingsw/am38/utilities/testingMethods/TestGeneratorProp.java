package it.polimi.ingsw.am38.utilities.testingMethods;

import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.ScoringTable;

public class TestGeneratorProp {
    public static PlayerHand createTestPlayerHand(){
        PlayerHand testPlayerHand = new PlayerHand(2,new ScoringTable());

        return testPlayerHand;
    }
}

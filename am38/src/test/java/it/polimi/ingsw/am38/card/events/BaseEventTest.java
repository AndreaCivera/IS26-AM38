package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.card.buildings.Building;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

public class BaseEventTest {
    protected PlayerHand playerHand;
    protected PlayerHand secondPlayerHand;
    protected PlayerHand thirdPlayerHand;

    protected ScoringTable scoringTable;
    protected ScoringTable secondScoringTable;
    protected ScoringTable thirdScoringTable;

    protected ModifierTable  modifierTable;
    protected  ModifierTable secondModifierTable;
    protected ModifierTable thirdModifierTable;

    protected List<PlayerHand> players;
    protected List<Building> buildings;

    @BeforeEach
    public void setUp() {
        playerHand = new PlayerHand(1);
        playerHand.init(null);

        secondPlayerHand = new PlayerHand(2);
        secondPlayerHand.init(null);

        thirdPlayerHand = new PlayerHand(3);
        thirdPlayerHand.init(null);

        scoringTable = playerHand.getScoringTable();
        secondScoringTable = secondPlayerHand.getScoringTable();
        thirdScoringTable = thirdPlayerHand.getScoringTable();

        modifierTable = playerHand.getModifierTable();
        secondModifierTable = secondPlayerHand.getModifierTable();
        thirdModifierTable = thirdPlayerHand.getModifierTable();

        players = new ArrayList<>();
        buildings = new ArrayList<>();
    }
}

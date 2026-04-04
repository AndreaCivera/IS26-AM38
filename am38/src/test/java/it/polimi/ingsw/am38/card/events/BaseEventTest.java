package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.ondraw.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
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
    protected List<BuildingOnEventEffect> buildings;

    protected IBuildingOnPlayVisitor noOpBuildingVisitor;

    @BeforeEach
    public void setUp() {
        GameConfiguration gameConfiguration = new GameConfiguration(3,69, "Mesos non fa paura");
        playerHand = new PlayerHand();
        playerHand.init(gameConfiguration);

        secondPlayerHand = new PlayerHand();
        secondPlayerHand.init(gameConfiguration);

        thirdPlayerHand = new PlayerHand();
        thirdPlayerHand.init(gameConfiguration);

        scoringTable = playerHand.getScoringTable();
        secondScoringTable = secondPlayerHand.getScoringTable();
        thirdScoringTable = thirdPlayerHand.getScoringTable();

        modifierTable = playerHand.getModifierTable();
        secondModifierTable = secondPlayerHand.getModifierTable();
        thirdModifierTable = thirdPlayerHand.getModifierTable();

        players = new ArrayList<>();
        buildings = new ArrayList<>();

        noOpBuildingVisitor = new IBuildingOnPlayVisitor() {
            @Override
            public void addBuildingAsListener(BuildingOnEventEffect building) {
                //no op;
            }
            @Override
            public void addBuildingAsListener(BuildingOnDrawEffect building){
                //no op;
            }
            @Override
            public void addBuildingAsListener(BuildingOnEndGameEffect building){
                //no op;
            }
        };
    }
}

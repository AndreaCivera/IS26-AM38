package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class BaseEventTest {
    protected PlayerHand playerHand;
    protected PlayerHand secondPlayerHand;
    protected PlayerHand thirdPlayerHand;

    protected ScoringTable scoringTable;
    protected ScoringTable secondScoringTable;
    protected ScoringTable thirdScoringTable;

    protected ModifierTable modifierTable;
    protected  ModifierTable secondModifierTable;
    protected ModifierTable thirdModifierTable;

    protected List<PlayerHand> players;
    protected List<BuildingOnEventEffect> buildings;

    protected IBuildingOnPlayVisitor noOpBuildingVisitor;

    @BeforeEach
    public void setUp() {
        GameConfiguration gameConfiguration = new GameConfiguration(3, BigInteger.ONE, "Mesos non fa paura", null);
        Totem totem1 = new Totem("First", ColorType.ORANGE);
        playerHand = new PlayerHand(totem1);

        Totem totem2 = new Totem("Second", ColorType.ORANGE);
        secondPlayerHand = new PlayerHand(totem2);

        Totem totem3 = new Totem("Third", ColorType.ORANGE);
        thirdPlayerHand = new PlayerHand(totem3);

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

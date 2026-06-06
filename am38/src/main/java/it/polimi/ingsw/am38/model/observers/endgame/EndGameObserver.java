package it.polimi.ingsw.am38.model.observers.endgame;

import it.polimi.ingsw.am38.database.DatabaseGameResultSaver;
import it.polimi.ingsw.am38.database.IGameResultSaver;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

import java.util.ArrayList;
import java.util.List;

public class EndGameObserver {
    private final List<Building> buildingOnEndGameEffect;
    private final List<PlayerHand> players;
    private final IVirtualView iView;
    private final IGameResultSaver gameResultSaver;

    public EndGameObserver(IVirtualView iView) {
        this(iView, new DatabaseGameResultSaver());
    }

    public EndGameObserver(IVirtualView iView, IGameResultSaver gameResultSaver) {
        this.iView = iView;
        this.gameResultSaver = gameResultSaver;
        this.buildingOnEndGameEffect = new ArrayList<>();
        this.players = new ArrayList<>();
    }

    public ScoringResults applyEndGameScoring() {
        for (Building building : buildingOnEndGameEffect) {
            building.applyEffect();
        }

        for (PlayerHand player : players) {
            PrestigePoint finalBonusPrestigePoint = new PrestigePoint(0);

            finalBonusPrestigePoint.add(
                    player.getScoringTable().getModifiers().get(ModifierKey.BUILDERSENDGAMEBONUS)
            );

            Integer numOfInventors = player.getScoringTable().getNumOfCharacters(CharacterType.INVENTOR);

            Integer countDifferentInvention = 0;
            for (Invention invention : Invention.values()) {
                if (player.getScoringTable().getNumOfInventions(invention) > 0) {
                    countDifferentInvention++;
                }
            }

            finalBonusPrestigePoint.add(
                    new PrestigePoint(numOfInventors * countDifferentInvention)
            );

            PrestigePoint bonusArtist = new PrestigePoint(
                    (player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST) / 2) * 10
            );
            finalBonusPrestigePoint.add(bonusArtist);

            finalBonusPrestigePoint.add(
                    player.getScoringTable().getModifiers().get(ModifierKey.BONUSBUILDINGENDGAME)
            );

            player.getScoringTable().addPrestigePoints(finalBonusPrestigePoint);
        }

        ScoringResults scoringResults = new ScoringResults(players);
        gameResultSaver.save(scoringResults);
        return scoringResults;
    }

    public void addPlayerListener(PlayerHand player) {
        players.add(player);
    }

    public void addBuildingAsListener(BuildingOnEndGameEffect building) {
        buildingOnEndGameEffect.add(building);
    }
}
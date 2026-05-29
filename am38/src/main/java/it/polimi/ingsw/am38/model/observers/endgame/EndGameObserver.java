package it.polimi.ingsw.am38.model.observers.endgame;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.database.ConnectionDBHandler;
import it.polimi.ingsw.am38.database.GameResultDAO;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EndGameObserver {
    private final List<Building> buildingOnEndGameEffect;
    private final List<PlayerHand> players;
    private final IVirtualView iView;
    private GameResultDAO gameResultDAO;

    public EndGameObserver(IVirtualView iView) {
        this.iView = iView;
        try{
            this.gameResultDAO = new GameResultDAO(new ConnectionDBHandler().getConnection());
        }
        catch(Exception e){
            System.out.println("Error in connecting to database, no connection inizialized");
        }

        this.buildingOnEndGameEffect = new ArrayList<Building>();
        this.players = new ArrayList<>();
    }

    public ScoringResults applyEndGameScoring() {
        // Effetti Bonus Building
        for (Building building : buildingOnEndGameEffect) {
            building.applyEffect();
        }

        for (PlayerHand player : players) {
            PrestigePoint finalBonusPrestigePoint = new PrestigePoint(0);

            // 1. PP Costruttori
            finalBonusPrestigePoint.add(
                    player.getScoringTable().getModifiers().get(ModifierKey.BUILDERSENDGAMEBONUS)
            );

            // 2. Numero di inventori per invenzioni diverse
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

            // 3. 10 PP ogni 2 Artisti
            PrestigePoint bonusArtist = new PrestigePoint(
                    (player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST) / 2) * 10
            );
            finalBonusPrestigePoint.add(bonusArtist);

            // 4. Bonus Building
            finalBonusPrestigePoint.add(
                    player.getScoringTable().getModifiers().get(ModifierKey.BONUSBUILDINGENDGAME)
            );

            player.getScoringTable().addPrestigePoints(finalBonusPrestigePoint);
        }

        return new ScoringResults(players);
    }

    public void applyDatabaseScoring(){
        try{
            List<GameResultEntry> scoringResults = gameResultDAO.getLeaderboard(players.size());
            iView.updateDatabaseScoring(scoringResults);
        } catch (SQLException e) {
            System.out.println("Error acquiring leaderboard");
        }
    }

    public void addPlayerListener(PlayerHand player){
        players.add(player);
    }

    public void addBuildingAsListener(BuildingOnEndGameEffect building){
        buildingOnEndGameEffect.add(building);
    }

}

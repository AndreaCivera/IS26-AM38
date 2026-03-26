package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringResults;
import it.polimi.ingsw.am38.card.buildings.*;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;

import java.util.ArrayList;
import java.util.List;

public class EndGameObserver {
    private List<Building> buildingOnEndGameEffect;
    private List<PlayerHand> players;

    public EndGameObserver() {
        this.buildingOnEndGameEffect = new ArrayList<Building>();
    }

    public ScoringResults applyEndGameScoring(){
        
        return new ScoringResults(players);
    }

    public void addPlayerListener(PlayerHand player){
        players.add(player);
    }

    public void addBuildingListener(BuildingOnEndGameEffect building){
        buildingOnEndGameEffect.add(building);
    }


}

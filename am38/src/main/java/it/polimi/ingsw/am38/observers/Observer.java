package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public class Observer implements IObserverTurnMachine{
    private List<PlayerHand> players;
    private BiddingTrail biddingTrail;

    private CardOnBoard cardOnBoard;

    private EventObserver eventEnabler;
    private EndGameObserver endGameEnabler;

    GameConfiguration configuration;

    public Observer(GameConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public void notifyChoseAction() {
        //TODO
    }

    @Override
    public Integer getCurrentRound() {
        // TODO
        return 0;
    }

    @Override
    public void notifyEndGame() {
        // TODO
    }

    @Override
    public void notifyEventApplication() {
        // TODO
    }

    @Override
    public void notifyPlayerTurn() {
        // TODO
    }

    @Override
    public void notifyInitGame() {
        // TODO
    }

    @Override
    public void notifyNextRound() {
        // TODO
    }


    private void activateBuilding(BuildingOnEndGameEffect building){
        endGameEnabler.addBuildingListener(building);
     }

     private void activateBuilding(BuildingOnEventEffect building){
        building.addAsEffectListener(eventEnabler);
     }




}

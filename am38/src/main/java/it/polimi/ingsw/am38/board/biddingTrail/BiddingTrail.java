package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;

import java.util.HashMap;
import java.util.Map;

public class BiddingTrail implements IBiddingTrail{
    private Map<Totem, Action> mapPlayerActions;

    public BiddingTrail() {
        this.mapPlayerActions = new HashMap<>();
    }

    public void setPlayerActions(Totem totem, Action action) {
        this.mapPlayerActions.put(totem, action);
    }

    public Action getPlayerAction(Totem totem) {
        return this.mapPlayerActions.get(totem);
    }
}
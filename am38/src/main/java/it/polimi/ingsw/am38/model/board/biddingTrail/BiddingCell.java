package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;


public class BiddingCell {
    private final Action action;
    private Totem totem;

    public BiddingCell(Action action) {
        this.action = action;
        this.totem = null;
    }

    public Action getAction() { return action;}
    public Totem getTotem() { return totem;}

    public void placeTotem(Totem totem) {
        this.totem = totem;
    }
    public boolean isFree(){ return this.totem == null; }
    protected void clear(){ this.totem = null;}
}

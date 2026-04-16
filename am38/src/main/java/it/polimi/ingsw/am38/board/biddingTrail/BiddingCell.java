package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.Totem;


public class BiddingCell {
    private final Action action;
    private Totem totem;

    public BiddingCell(Action action) {
        this.action = action;
        this.totem = null;
    }

    protected Action getAction() { return action;}
    protected Totem getTotem() { return totem;}

    public void placeTotem(Totem totem) {
        this.totem = totem;
    }
    protected boolean isFree(){ return this.totem == null; }
    protected void clear(){ this.totem = null;}
}

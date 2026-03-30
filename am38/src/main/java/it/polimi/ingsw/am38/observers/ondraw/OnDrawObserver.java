package it.polimi.ingsw.am38.observers.ondraw;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;

public class OnDrawObserver{
    // Observer che fa eseguire i turni dei player
    // Bidding Trail manda la lista di Totem per l'ordine di Turno
    // Bidding Trail è il listener per i PlayerTurn tramite l'interfaccia IPlayerTurn (da implementare)

    private IBiddingTrailListeningToPlayerTurn biddingTrail;

    public void addListener(BiddingTrail biddingTrail){
        this.biddingTrail =  biddingTrail;
    }
}

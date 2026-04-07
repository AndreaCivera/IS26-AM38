package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;

import java.util.List;

public class PlayerTurnObserver {
    // Observer che fa eseguire i turni dei player
    // Bidding Trail manda la lista di Totem per l'ordine di Turno
    // Bidding Trail è il listener per i PlayerTurn tramite l'interfaccia IPlayerTurn (da implementare)

    private List<BuildingOnDrawEffect> buildingsOnDrawEffect;
    private IBiddingTrailListeningToPlayerTurn biddingTrail;
    private List<PlayerHand> playerHands;



    private Integer currentTurn;

    public PlayerTurnObserver(Integer currentTurn) {
        this.currentTurn = 0;
    }

    public void addListener(BiddingTrail biddingTrail){
        this.biddingTrail =  biddingTrail;
    }

    public void addListener(PlayerHand p){
        this.playerHands.add(p);
    }

    public void applyPlayerTurn(){
        Totem t;
        List<PlayerHand> temp;
        for (int i = 0; i < biddingTrail.getTotemsOrder().size(); i++){
            t = biddingTrail.getTotemsOrder().get(i);
            // temp.add(playerHands.)
            // Ordine in locale della PlayerHand come la lista di Totem

        }

        for (PlayerHand p : playerHands){
            playerTurn(p);
        }

        currentTurn++;
    }

    private void playerTurn(PlayerHand playerHand){

    }

    public Integer getCurrentTurn() {
        return currentTurn;
    }

    public void addBuildingAsListener(BuildingOnDrawEffect b){
        buildingsOnDrawEffect.add(b);
    }
}

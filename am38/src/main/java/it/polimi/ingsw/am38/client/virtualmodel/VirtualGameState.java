package it.polimi.ingsw.am38.client.virtualmodel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VirtualGameState{
    private String gameName;
    private VirtualBiddingTrail biddingTrail;
    private VirtualCardOnBoard cardOnBoard;
    private List<VirtualPlayerHand> playerHands;

    public VirtualGameState(String gameName, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.gameName = gameName;
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = new ArrayList<>();
    }

    public VirtualGameState(){
        this.gameName = null;
        this.biddingTrail = null;
        this.cardOnBoard = null;
        this.playerHands = new ArrayList<>();
    }

    public String getGameName() {
        return gameName;
    }

    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    public List<VirtualPlayerHand> getPlayerHands() {
        return playerHands;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public void setBiddingTrail(VirtualBiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    public void setCardOnBoard(VirtualCardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    public void addTotem(VirtualTotem totem) {
        playerHands.add(new VirtualPlayerHand(totem, null));
    }

    public List<VirtualTotem> getPlayersInLobby() {
        return playerHands.stream().map(c-> c.getTotem()).toList();
    }

    public void add(StartGameVirtualGameState startGameVirtualGameState) {
        this.biddingTrail = startGameVirtualGameState.getBiddingTrail();
        this.cardOnBoard = startGameVirtualGameState.getCardOnBoard();
    }
}
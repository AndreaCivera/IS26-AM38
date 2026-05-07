package it.polimi.ingsw.am38.client.virtualmodel;

import java.util.List;
import java.util.Map;

public class VirtualGameState{
    private final String gameName;
    private final List<VirtualTotem> totems;
    private final VirtualBiddingTrail biddingTrail;
    private final VirtualCardOnBoard cardOnBoard;
    private Map<VirtualTotem, VirtualPlayerHand> playerHands;

    public VirtualGameState(String gameName, List<VirtualTotem> totems, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.gameName = gameName;
        this.totems = totems;
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
    }

    public String getGameName() {
        return gameName;
    }

    public List<VirtualTotem> getTotems() {
        return totems;
    }

    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    public Map<VirtualTotem, VirtualPlayerHand> getPlayerHands() {
        return playerHands;
    }
}
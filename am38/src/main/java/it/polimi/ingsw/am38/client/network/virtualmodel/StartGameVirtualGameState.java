package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.Map;

public class StartGameVirtualGameState {
    private final VirtualBiddingTrail biddingTrail;
    private final VirtualCardOnBoard cardOnBoard;
    private final Map<VirtualTotem, VirtualScoringTable> playerHands;

    public StartGameVirtualGameState(Map<VirtualTotem, VirtualScoringTable> map, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = map;
    }

    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    public Map<VirtualTotem, VirtualScoringTable> getPlayerHands() {
        return playerHands;
    }
}

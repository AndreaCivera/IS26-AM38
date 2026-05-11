package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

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

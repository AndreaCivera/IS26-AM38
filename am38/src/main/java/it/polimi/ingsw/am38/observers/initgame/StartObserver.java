package it.polimi.ingsw.am38.observers.initgame;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public class StartObserver {
    List<IInitListener> playersInitListeners;
    IInitListener cardOnBoardInitListener;
    IInitListener biddingInitListener;

    GameConfiguration configuration;

    public StartObserver(GameConfiguration configuration) {
        this.configuration = configuration;
    }

    public void addListener(PlayerHand playerHand) {
        playersInitListeners.add(playerHand);
    }

    public void addListener(CardOnBoard cardOnBoard) {
        cardOnBoardInitListener = cardOnBoard;
    }

    public void addListener(BiddingTrail biddingTrail) {
        biddingInitListener = biddingTrail;
    }

    public void init(){
        biddingInitListener.init(configuration);
        cardOnBoardInitListener.init(configuration);
        for(IInitListener listener : playersInitListeners){
            listener.init(configuration);
        }
    }
}

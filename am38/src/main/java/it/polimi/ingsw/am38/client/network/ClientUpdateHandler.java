package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientUpdateHandler implements Runnable{
    private final MessageServerQueue serverQueue;
    private final IView view;
    private final Map<Class<?>, handleUpdateMessageMethod> messageMethodMap;

    Boolean running = true;

    public ClientUpdateHandler(MessageServerQueue serverQueue, IView view){
        this.view = view;
        this.serverQueue = serverQueue;
        this.messageMethodMap = new HashMap<>();
        messageMethodMap.put(NewPlayerConnectedUpdate.class, (handleUpdateMessageMethod<NewPlayerConnectedUpdate>) this::handle);
    }

    @Override
    public void run() {
        while(running){
            try {
                ServerMessage msg = serverQueue.take();
                if (msg instanceof NewPlayerConnectedUpdate) {
                    handle((NewPlayerConnectedUpdate) msg);
                }
                if (msg instanceof GameLobbyListUpdate) {
                    handle((GameLobbyListUpdate) msg);
                }
                if (msg instanceof ChooseCardUpdate){
                    handle((ChooseCardUpdate) msg);
                }
                if (msg instanceof AcceptedConnectionUpdate){
                    handle((AcceptedConnectionUpdate) msg);
                }
                if (msg instanceof StartGameUpdate){
                    handle((StartGameUpdate) msg);
                }
                if (msg instanceof SetPositionUpdate){
                    handle((SetPositionUpdate) msg);
                }
                if (msg instanceof RoundEndedUpdate){
                    handle((RoundEndedUpdate) msg);
                }
                if (msg instanceof NewPlayerStateUpdate){
                    handle((NewPlayerStateUpdate) msg);
                }
                if (msg instanceof EndGameScoringUpdate){
                    handle((EndGameScoringUpdate) msg);
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void handle(NewPlayerConnectedUpdate newPlayerConnectedUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(newPlayerConnectedUpdate.getNewPlayer());
        view.onNewPlayerConnected(totem);
    }

    private void handle(GameLobbyListUpdate  gameLobbyListUpdate){
        view.onConnectionToLobby(gameLobbyListUpdate.getGameList());
    }

    private void handle(ChooseCardUpdate chooseCardUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(chooseCardUpdate.getPlayerTotem());
        List<CardId> cardIds = new ArrayList<>();
        for (CardDTO card : chooseCardUpdate.getChosenCard()){
            cardIds.add(card.Id());
        }
        view.onChooseCard(totem, cardIds);
    }

    private void handle(AcceptedConnectionUpdate acceptedConnectionUpdate){
        //TODO
    }

    private void handle(StartGameUpdate startGameUpdate){
        VirtualGameState gameState = DTOVirtualMapper.convertTo(startGameUpdate.getGameStateDTO());
        view.onStartGame(gameState);
    }

    private void handle(SetPositionUpdate setPositionUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(setPositionUpdate.getTotem());
        view.onSetPosition(totem, setPositionUpdate.getPosition());
    }

    private void handle(RoundEndedUpdate roundEndedUpdate){
        VirtualGameState gameState = DTOVirtualMapper.convertTo(roundEndedUpdate.getGameStateDTO());
        view.onRoundEnded(gameState, roundEndedUpdate.getRoundNumber());
    }

    private void handle(NewPlayerStateUpdate newPlayerStateUpdate){
        //TODO
    }

    private void handle(EndGameScoringUpdate endGameScoringUpdate){
        view.onEndGame(endGameScoringUpdate.getScoringResultsDTO());
    }

    private void handle(ErrorSocketConnectionMessage errorSocketConnectionMessage){
        //TODO
    }

    private void handle(ErrorGameMessage errorGameMessage){
        view.onGameException(errorGameMessage.getGameException());
    }

    private void handle(ErrorConnectionMessage errorConnectionMessage){
        //TODO
    }
}
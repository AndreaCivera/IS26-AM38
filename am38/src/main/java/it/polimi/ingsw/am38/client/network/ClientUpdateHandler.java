package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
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
    private final HeartbeatManager heartbeatManager;

    private final Map<Class<?>, HandleUpdateMessageMethod<?>> messageMethodMap;

    private volatile boolean running = true;

    public ClientUpdateHandler(MessageServerQueue serverQueue, IView view, HeartbeatManager heartbeatManager) {
        this.view = view;
        this.serverQueue = serverQueue;
        this.heartbeatManager = heartbeatManager;
        this.messageMethodMap = new HashMap<>();
        register(NewPlayerConnectedUpdate.class, this::handle);
        register(GameLobbyListUpdate.class, this::handle);
        register(ChooseCardUpdate.class, this::handle);
        register(AcceptedConnectionUpdate.class, this::handle);
        register(StartGameUpdate.class, this::handle);
        register(SetPositionUpdate.class, this::handle);
        register(RoundEndedUpdate.class, this::handle);
        register(NewPlayerStateUpdate.class, this::handle);
        register(EndGameScoringUpdate.class, this::handle);
        register(ErrorSocketConnectionMessage.class, this::handle);
        register(ErrorGameMessage.class, this::handle);
        register(ErrorConnectionMessage.class, this::handle);
        register(SelectedGameLobbyUpdate.class, this::handle);
        register(Pong.class, this::handle);
    }

    private <T extends ServerMessage> void register(Class<T> clazz, HandleUpdateMessageMethod<T> handler) {
        messageMethodMap.put(clazz, handler);
    }

    @Override
    public void run() {
        while(running){
            try {
                ServerMessage msg = serverQueue.take();
                dispatch(msg);
            } catch (InterruptedException e) {
                System.out.println("HANDLER INTERRUPTED");
                throw new RuntimeException(e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends ServerMessage> void dispatch(T msg) {
        HandleUpdateMessageMethod<T> handler = (HandleUpdateMessageMethod<T>) messageMethodMap.get(msg.getClass());
        if (handler != null) {
            heartbeatManager.notifyServerAlive();
            handler.handle(msg);
        } else {
            System.err.println("No handler for " + msg.getClass());
        }
    }

    private void handle(NewPlayerConnectedUpdate newPlayerConnectedUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(newPlayerConnectedUpdate.getNewPlayer());
        new Thread(() -> view.onNewPlayerConnected(totem)).start();
    }

    private void handle(GameLobbyListUpdate  gameLobbyListUpdate){
        new Thread(() -> view.onConnectionToLobby(gameLobbyListUpdate.getGameList())).start();
    }

    private void handle(ChooseCardUpdate chooseCardUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(chooseCardUpdate.getPlayerTotem());
        List<CardId> cardIds = new ArrayList<>();
        for (CardDTO card : chooseCardUpdate.getChosenCard()){
            cardIds.add(card.Id());
        }
        new Thread(() -> view.onChooseCard(totem, cardIds)).start();
    }

    private void handle(AcceptedConnectionUpdate acceptedConnectionUpdate){
        heartbeatManager.start();
        new Thread(() -> view.onAcceptedConnection(acceptedConnectionUpdate.getTotem())).start();
    }

    private void handle(StartGameUpdate startGameUpdate){
        VirtualGameState gameState = DTOVirtualMapper.convertTo(startGameUpdate.getGameStateDTO());
        new Thread(() -> view.onStartGame(gameState)).start();
    }

    private void handle(SetPositionUpdate setPositionUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(setPositionUpdate.getTotem());
        new Thread(() -> view.onSetPosition(totem, setPositionUpdate.getPosition())).start();
    }

    private void handle(RoundEndedUpdate roundEndedUpdate){
        VirtualGameState gameState = DTOVirtualMapper.convertTo(roundEndedUpdate.getGameStateDTO());
        new Thread(() -> view.onRoundEnded(gameState, roundEndedUpdate.getRoundNumber())).start();
    }

    private void handle(NewPlayerStateUpdate newPlayerStateUpdate){
        //TODO
    }

    private void handle(EndGameScoringUpdate endGameScoringUpdate){
        new Thread(() -> view.onEndGame(endGameScoringUpdate.getScoringResultsDTO())).start();
    }

    private void handle(ErrorSocketConnectionMessage errorSocketConnectionMessage){
        //TODO
    }

    private void handle(ErrorGameMessage errorGameMessage){
        new Thread(() -> view.onGameException(errorGameMessage.getGameException())).start();
    }

    private void handle(ErrorConnectionMessage errorConnectionMessage){
        //TODO
    }

    private void handle(SelectedGameLobbyUpdate selectedGameLobbyUpdate){
        List<VirtualTotem> totems = new ArrayList<>();
        for(TotemDTO totemDTO : selectedGameLobbyUpdate.getPlayers()){
            VirtualTotem totem = DTOVirtualMapper.convertTo(totemDTO);
            totems.add(totem);
        }
        new Thread(() -> view.onSelectedGameLobby(totems)).start();
    }

    private void handle(Pong pong){
        System.out.println("Bong Ricevuto");
        heartbeatManager.notifyPong();
    }

    public MessageServerQueue getServerQueue() {
        return serverQueue;
    }
}
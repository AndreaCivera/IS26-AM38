package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.client.network.ping.HeartbeatManager;
import it.polimi.ingsw.am38.client.network.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameStateEndRound;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientUpdateHandler implements Runnable {

    private final MessageServerQueue serverQueue;
    private final IView view;
    private final HeartbeatManager heartbeatManager;

    private final Map<Class<?>, HandleUpdateMessageMethod<?>> messageMethodMap;

    private volatile boolean running = true;

    public ClientUpdateHandler(MessageServerQueue serverQueue, IView view, HeartbeatManager heartbeatManager) {
        this.serverQueue = serverQueue;
        this.view = view;
        this.heartbeatManager = heartbeatManager;
        this.messageMethodMap = new HashMap<>();

        register(PlayerReconnectedUpdate.class, this::handle);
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
        register(PlayerInLobbyUpdate.class, this::handle);
        register(Pong.class, this::handle);
        register(EventEffectUpdate.class, this::handle);
        register(DatabaseScoringUpdate.class,this::handle);
        register(PlayerDisconnectedUpdate.class, this::handle);
        register(QuitFromLobbyUpdate.class, this::handle);
        register(ReconnectionWaitingUpdate.class, this::handle);
        register(ReconnectionAcceptedUpdate.class, this::handle);
    }

    private <T extends ServerMessage> void register(Class<T> clazz, HandleUpdateMessageMethod<T> handler) {
        messageMethodMap.put(clazz, handler);
    }

    @Override
    public void run() {
        while (running) {
            try {
                ServerMessage msg = serverQueue.take();
                dispatch(msg);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
                System.out.println("HANDLER INTERRUPTED");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends ServerMessage> void dispatch(T msg) {
        HandleUpdateMessageMethod<T> handler =
                (HandleUpdateMessageMethod<T>) messageMethodMap.get(msg.getClass());

        if (handler != null) {
            heartbeatManager.notifyServerAlive();
            try{
                handler.handle(msg);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.err.println("No handler for " + msg.getClass());
        }
    }

    private void handle(NewPlayerConnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getNewPlayer());
        view.onNewPlayerConnected(totem);
    }

    private void handle(GameLobbyListUpdate update) {
        view.onConnectionToLobby(update.getGameList());
    }

    private void handle(ChooseCardUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getPlayerTotem());

        List<CardId> cardIds = new ArrayList<>();
        for (CardDTO card : update.getChosenCard()) {
            cardIds.add(card.Id());
        }

        view.onChooseCard(totem, cardIds, update.getNewFoodPoints(), update.getNewPrestigePoints());
    }

    private void handle(AcceptedConnectionUpdate update) {
        heartbeatManager.start();
        view.onAcceptedConnection(update.getTotem());
    }

    private void handle(ReconnectionWaitingUpdate update){
        heartbeatManager.start();
        view.onReconnectionWaiting();
    }

    private void handle(StartGameUpdate update) {
        VirtualGameState gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onStartGame(gameState);
    }

    private void handle(SetPositionUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onSetPosition(totem, update.getPosition());
    }

    private void handle(RoundEndedUpdate update) {
        VirtualGameStateEndRound gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());

        view.onRoundEnded(gameState, update.getRoundNumber());
    }

    private void handle(NewPlayerStateUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotemDTO());
        view.onNewPlayerState(update.getPlayerState(), totem);
    }

    private void handle(EndGameScoringUpdate update) {
        view.onEndGame(update.getScoringResultsDTO());
    }

    private void handle(ErrorSocketConnectionMessage update) {
       view.onSocketConnectionError();
    }

    private void handle(ErrorGameMessage update) {
        view.onGameException(update.getGameException());
    }

    private void handle(ErrorConnectionMessage update) {
        view.onConnectionError(update.getConnectionException().getErrorType());
    }


    private void handle(PlayerInLobbyUpdate update) {
        Map<VirtualTotem, PlayerState> virtualMap = new HashMap<>();

        for (PlayerInLobbyDTO dto : update.getPlayerInLobby()) {
            VirtualTotem totem = DTOVirtualMapper.convertTo(dto.totemDTO());
            virtualMap.put(totem, dto.playerState());
        }

        view.onShowPlayerInLobby(virtualMap);
    }

    private void handle(EventEffectUpdate eventEffectUpdate){
        view.onEventApplied(eventEffectUpdate.getEffectOnPlayers(), eventEffectUpdate.getEvent().Id());
    }

    private void handle(Pong pong) {
        heartbeatManager.notifyPong();
    }

    private void handle(DatabaseScoringUpdate update) {
        view.onDatabaseScoring(update.getScoringResults());
    }

    private void handle(PlayerReconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerReconnected(totem);
    }

    private void handle(PlayerDisconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerDisconnected(totem, update.getGamePhase());
    }

    private void handle(ReconnectionAcceptedUpdate update) {
        VirtualGameState gameState = DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onPlayerReconnectionAccepted(update.getTotem(), gameState);
    }

    public void stop() {
        running = false;
    }

    private void handle(QuitFromLobbyUpdate update){
        heartbeatManager.stop();
        view.onResetAfterDisconnection();
    }
}
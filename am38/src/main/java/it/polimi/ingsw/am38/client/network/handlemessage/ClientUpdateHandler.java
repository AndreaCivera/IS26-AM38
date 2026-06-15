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

/**
 * Runnable responsible for consuming server update messages and forwarding them to the view.
 *
 * <p>The handler pulls messages from a {@code MessageServerQueue}, dispatches each
 * message to the registered handler method and notifies the {@link HeartbeatManager}
 * that the server is alive. Handlers typically convert DTOs into virtual model
 * objects (via {@code DTOVirtualMapper}) and call the appropriate {@code IView}
 * callback.</p>
 */
public class ClientUpdateHandler implements Runnable {

    private final MessageServerQueue serverQueue;
    private final IView view;
    private final HeartbeatManager heartbeatManager;

    private final Map<Class<?>, HandleUpdateMessageMethod<?>> messageMethodMap;

    private volatile boolean running = true;

    /**
     * Create a new ClientUpdateHandler.
     *
     * @param serverQueue      queue from which server messages are consumed
     * @param view             view callbacks to notify about updates
     * @param heartbeatManager heartbeat manager used to keep the connection alive
     */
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
        register(ErrorRmiConnectionMessage.class, this::handle);
        register(NewPlayerTurnUpdate.class, this:: handle);
    }

    /**
     * Register a handler for a given server message class.
     *
     * @param clazz   the server message class to register
     * @param handler the handling method for the message
     * @param <T>     concrete type of ServerMessage
     */
    private <T extends ServerMessage> void register(Class<T> clazz, HandleUpdateMessageMethod<T> handler) {
        messageMethodMap.put(clazz, handler);
    }

    @Override
    public void run() {
        // Main loop: take messages from the server queue and dispatch them.
        while (running) {
            try {
                ServerMessage msg = serverQueue.take();
                dispatch(msg);
            } catch (InterruptedException e) {
                // Preserve interrupt status and stop processing
                Thread.currentThread().interrupt();
                running = false;
                System.out.println("HANDLER INTERRUPTED");
            } catch (Exception e) {
                // Unexpected exceptions are logged but do not necessarily stop the loop
                e.printStackTrace();
            }
        }
    }

    /**
     * Dispatch a server message to its registered handler.
     *
     * <p>If a handler exists, the heartbeat manager is notified that the server is
     * alive and the handler is invoked. If no handler is registered for the message
     * class, an error is logged.</p>
     *
     * @param msg the server message to dispatch
     * @param <T> concrete type of ServerMessage
     */
    @SuppressWarnings("unchecked")
    private <T extends ServerMessage> void dispatch(T msg) {
        HandleUpdateMessageMethod<T> handler =
                (HandleUpdateMessageMethod<T>) messageMethodMap.get(msg.getClass());

        if (handler != null) {
            // Update heartbeat since we received activity from server
            heartbeatManager.notifyServerAlive();
            try {
                handler.handle(msg);
            } catch (Exception e) {
                // Handler exceptions should not crash the dispatcher
                e.printStackTrace();
            }
        } else {
            System.err.println("No handler for " + msg.getClass());
        }
    }

    /**
     * Handle notification that a new player connected to the game.
     * Converts the DTO to a virtual model object and notifies the view.
     */
    private void handle(NewPlayerConnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getNewPlayer());
        view.onNewPlayerConnected(totem);
    }

    /**
     * Handle a lobby list update and pass it to the view.
     */
    private void handle(GameLobbyListUpdate update) {
        view.onConnectionToLobby(update.getGameList());
    }

    /**
     * Handle a choose-card update: convert chosen cards and player to virtual types
     * and notify the view about the selection and updated points.
     */
    private void handle(ChooseCardUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getPlayerTotem());

        List<CardId> cardIds = new ArrayList<>();
        for (CardDTO card : update.getChosenCard()) {
            cardIds.add(card.Id());
        }

        view.onChooseCard(totem, cardIds, update.getNewFoodPoints(), update.getNewPrestigePoints());
    }

    /**
     * Handle the server acceptance of the connection. Starts heartbeat and
     * notifies the view about the assigned totem.
     */
    private void handle(AcceptedConnectionUpdate update) {
        heartbeatManager.start();
        view.onAcceptedConnection(update.getTotem());
    }

    /**
     * Handle a reconnection waiting update: restart heartbeat and inform the view
     * that it should show the reconnection-waiting state.
     */
    private void handle(ReconnectionWaitingUpdate update){
        heartbeatManager.start();
        view.onReconnectionWaiting();
    }

    /**
     * Handle the start-game message by converting the DTO into the virtual game
     * state and passing it to the view.
     */
    private void handle(StartGameUpdate update) {
        VirtualGameState gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onStartGame(gameState);
    }

    /**
     * Handle a set-position update: convert to virtual totem and forward the
     * requested position to the view.
     */
    private void handle(SetPositionUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onSetPosition(totem, update.getPosition());
    }

    /**
     * Handle end-of-round update: map DTO to virtual end-round state and notify
     * the view with the round number.
     */
    private void handle(RoundEndedUpdate update) {
        VirtualGameStateEndRound gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());

        view.onRoundEnded(gameState, update.getRoundNumber());
    }

    /**
     * Handle updates about a player's state and pass converted virtual totem to the view.
     */
    private void handle(NewPlayerStateUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotemDTO());
        view.onNewPlayerState(update.getPlayerState(), totem);
    }

    /**
     * Handle final scoring at the end of the game and forward results to the view.
     */
    private void handle(EndGameScoringUpdate update) {
        view.onEndGame(update.getScoringResultsDTO());
    }

    /**
     * Handle a socket connection error message by notifying the view.
     */
    private void handle(ErrorSocketConnectionMessage update) {
       view.onSocketConnectionError();
    }

    /**
     * Handle a game-specific error message by forwarding the exception to the view.
     */
    private void handle(ErrorGameMessage update) {
        view.onGameException(update.getGameException());
    }

    /**
     * Handle a connection error message and notify the view with the error type.
     */
    private void handle(ErrorConnectionMessage update) {
        view.onConnectionError(update.getConnectionException().getErrorType());
    }


    /**
     * Handle the players-in-lobby update, converting each DTO entry to virtual
     * types and providing the map to the view.
     */
    private void handle(PlayerInLobbyUpdate update) {
        Map<VirtualTotem, PlayerState> virtualMap = new HashMap<>();

        for (PlayerInLobbyDTO dto : update.getPlayerInLobby()) {
            VirtualTotem totem = DTOVirtualMapper.convertTo(dto.totemDTO());
            virtualMap.put(totem, dto.playerState());
        }

        view.onShowPlayerInLobby(virtualMap);
    }

    /**
     * Handle an event effect update by forwarding the affected players and event id
     * to the view.
     */
    private void handle(EventEffectUpdate eventEffectUpdate){
        view.onEventApplied(eventEffectUpdate.getEffectOnPlayers(), eventEffectUpdate.getEvent().Id());
    }

    /**
     * Handle a pong reply from the server: notify the heartbeat manager to reset
     * the last-received timestamp.
     */
    private void handle(Pong pong) {
        heartbeatManager.notifyPong();
    }

    /**
     * Handle database scoring update and notify the view with the results.
     */
    private void handle(DatabaseScoringUpdate update) {
        view.onDatabaseScoring(update.getScoringResults());
    }

    /**
     * Handle player reconnection by converting the totem and informing the view.
     */
    private void handle(PlayerReconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerReconnected(totem);
    }

    /**
     * Handle player disconnection and notify the view with the player's virtual
     * totem and current game phase.
     */
    private void handle(PlayerDisconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerDisconnected(totem, update.getGamePhase());
    }

    /**
     * Handle successful reconnection acceptance: provide the totem and the
     * restored virtual game state to the view.
     */
    private void handle(ReconnectionAcceptedUpdate update) {
        VirtualGameState gameState = DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onPlayerReconnectionAccepted(update.getTotem(), gameState);
    }

    /**
     * Stop the handler loop. After calling this method the run() loop will exit.
     */
    public void stop() {
        running = false;
    }

    /**
     * Handle the player quitting the lobby: stop heartbeat checking and reset
     * the view to the disconnected state.
     */
    private void handle(QuitFromLobbyUpdate update){
        heartbeatManager.stop();
        view.onResetAfterDisconnection();
    }

    private void handle(NewPlayerTurnUpdate update) {
        view.onNewPlayerOrder(DTOVirtualMapper.convertTo(update.getPlayerTurns()));
    }

    private void handle(ErrorRmiConnectionMessage update){
        view.onRmiConnectionError();
    }
}
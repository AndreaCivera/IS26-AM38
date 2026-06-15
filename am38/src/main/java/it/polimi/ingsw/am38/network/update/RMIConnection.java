package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.RemoteException;
import java.util.List;

/**
 * Connection adapter that forwards server updates to an RMI client callback.
 *
 * <p>This class implements {@link IConnection} and delegates update calls to a
 * remote {@link Callback} instance. Remote invocations are wrapped through the
 * {@link #safeCall(Runnable)} helper which marks the connection as closed on failure
 * and records the timestamp of the last successful call.</p>
 */
public class RMIConnection implements IConnection {

    /**
     * The remote callback used to notify the client.
     */
    private final Callback callback;

    /**
     * Timestamp (epoch millis) of the last successful remote call.
     */
    private volatile long lastSuccesfulCall = System.currentTimeMillis();

    /**
     * Whether this logical connection has been marked closed due to remote errors.
     */
    private volatile boolean closed;

    /**
     * Constructs an RMI-based connection adapter using the provided callback.
     *
     * @param callback the remote callback used to forward updates
     */
    public RMIConnection(Callback callback) {
        this.callback = callback;
    }

    /**
     * Safely executes a remote call provided as a {@link Runnable}.
     *
     * <p>If the connection is already closed the runnable is not executed.
     * On exception the connection is marked as closed and a message is printed.</p>
     *
     * @param remoteCall the remote invocation to execute
     */
    private void safeCall(Runnable remoteCall){
        try {
            if (closed) return;

            remoteCall.run();
            lastSuccesfulCall = System.currentTimeMillis();

        } catch (Exception e) {
            closed = true;
            System.out.println("[RMI] Client disconnected: " + e.getMessage());
        }
    }

    /**
     * Sends a start-game update to the client.
     *
     * @param gameStateDTO the game state DTO representing the start of the game
     */
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        safeCall(() -> {
            try {
                callback.onStartGame(gameStateDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends a set-position update to the client.
     *
     * @param totemDTO the totem DTO
     * @param position the position index
     */
    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        safeCall(() -> {
            try {
                callback.onSetPosition(totemDTO, position);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends a round-ended update to the client.
     *
     * @param gameStateDTO the end-round game state DTO
     * @param roundNumber the round number that ended
     */
    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        safeCall(() -> {
            try {
                callback.onRoundEnded(gameStateDTO, roundNumber);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends the end-game scoring results to the client.
     *
     * @param scoringResultsDTO the scoring results DTO
     */
    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        safeCall(() -> {
            try {
                callback.onEndGame(scoringResultsDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends a choose-card request to the client.
     *
     * @param totemDTO the player's totem DTO
     * @param cardDTOList list of card DTOs to choose from
     * @param newFoofPoints new food points (note: parameter name kept as in source)
     * @param newPrestigePoints new prestige points
     */
    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoofPoints, Integer newPrestigePoints) {
        safeCall(() -> {
            try {
                callback.onChooseCard(totemDTO, cardDTOList,  newFoofPoints, newPrestigePoints);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends a pong/heartbeat to the client.
     */
    @Override
    public void updatePong() {
        safeCall(()-> {
            try {
                callback.onPong();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that their connection was accepted and provides the assigned totem.
     *
     * @param totem the assigned totem
     */
    @Override
    public void updateAcceptedConnection(Totem totem) {
        safeCall(() -> {
            try {
                callback.updateAcceptedConnection(totem);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that a new player joined.
     *
     * @param totemDTO the DTO of the new player
     */
    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        safeCall(() -> {
            try {
                callback.onAddNewPlayer(totemDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client about a player's state change.
     *
     * @param totemDTO the player's totem DTO
     * @param playerState the new player state
     */
    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        safeCall(() -> {
            try {
                callback.onNewStatePlayer(totemDTO, playerState);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that event effects were applied.
     *
     * @param eventEffects list of applied event effects
     * @param eventCardDTO the related event card DTO
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO eventCardDTO) {
        safeCall(() -> {
            try {
                callback.updateEventApplied(eventEffects, eventCardDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        safeCall(() -> {
            try {
                callback.updateNewPlayerTurn(playerTurns);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Sends leaderboard data retrieved from the database to the client.
     *
     * @param leaderBoard list of {@link GameResultEntry} entries
     */
    @Override
    public void updateScoringDatabase(List<GameResultEntry> leaderBoard) {
        safeCall(() -> {
            try{
                callback.onScoringDatabase(leaderBoard);
            }
            catch (RemoteException e){
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Forwards a game-related error to the client.
     *
     * @param error the {@link GameException} to send
     */
    @Override
    public void updateError(GameException error) {
        safeCall(() -> {
            try {
                callback.onError(error);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Returns whether the connection has been marked as closed.
     *
     * @return true if closed, false otherwise
     */
    @Override
    public Boolean isClosed() {
        return closed;
    }

    /**
     * Closes the connection: attempts to close the remote callback and marks this connection closed.
     */
    @Override
    public void close() {
        if (closed) return;

        try {
            callback.close();
        } catch (Exception ignored) {}

        closed = true;
    }

    /**
     * Forwards a connection-related error to the client.
     *
     * @param error the {@link ConnectionException} to send
     */
    @Override
    public void updateError(ConnectionException error) {
        safeCall(() -> {
            try {
                callback.onError(error);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the reconnected player's totem DTO
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        safeCall(() -> {
            try{
                callback.updatePlayerReconnected(totemDTO);
            }
            catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that a player disconnected and provides the current game phase.
     *
     * @param totemDTO the disconnected player's totem DTO
     * @param currentGamePhase the current {@link GamePhase}
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase currentGamePhase) {
        safeCall(() -> {
            try {
                callback.updatePlayerDisconnected(totemDTO, currentGamePhase);
            }
            catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Informs the client that the server is waiting for the player's reconnection.
     */
    @Override
    public void updatePlayerWaitingForReconnecting(){
        safeCall(() ->{
            try{
                callback.onReconnectionWaiting();
            }
            catch (RemoteException e){
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Activates the player on the client side by sending the full game state.
     *
     * @param gameStateDTO the current {@link GameStateDTO}
     * @param totem the player's {@link Totem}
     */
    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem){
        safeCall(() -> {
            try {
                callback.onPlayerActivated(totem, gameStateDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
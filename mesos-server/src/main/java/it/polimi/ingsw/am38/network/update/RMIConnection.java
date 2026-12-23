package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.RemoteException;
import java.util.List;

/**
 * RMI-based implementation of {@link IConnection}.
 *
 * <p>This class forwards server updates to a remote client through a {@link Callback}.
 * Each update method delegates the corresponding notification to the callback.</p>
 *
 * <p>Remote invocations are executed through {@link #safeCall(Runnable)}. If a remote
 * call fails, the connection is marked as closed and further calls are ignored.</p>
 */
public class RMIConnection implements IConnection {

    private final Callback callback;

    private volatile long lastSuccesfulCall = System.currentTimeMillis();

    private volatile boolean closed;

    /**
     * Creates a new RMI connection using the specified client callback.
     *
     * @param callback the remote callback used to send updates to the client
     */
    public RMIConnection(Callback callback) {
        this.callback = callback;
    }

    /**
     * Executes a remote callback operation safely.
     *
     * <p>If this connection is already closed, the operation is ignored. If the
     * operation fails, the connection is marked as closed. After a successful call,
     * the timestamp of the last successful invocation is updated.</p>
     *
     * @param remoteCall the remote operation to execute
     */
    private void safeCall(Runnable remoteCall) {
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
     * Sends the initial game state to the client when the game starts.
     *
     * @param gameStateDTO the DTO containing the initial game state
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
     * Notifies the client that a totem has been placed in a specific position.
     *
     * @param totemDTO the DTO representing the positioned totem
     * @param position the position assigned to the totem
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
     * Sends the end-of-round game state to the client.
     *
     * @param gameStateDTO the DTO containing the game state at the end of the round
     * @param roundNumber the number of the round that has ended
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
     * Sends the final scoring results to the client.
     *
     * @param scoringResultsDTO the DTO containing the final scoring results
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
     * Notifies the client that a player must choose one or more cards.
     *
     * @param totemDTO the DTO representing the player involved in the choice
     * @param cardDTOList the list of cards available for the choice
     * @param newFoofPoints the updated amount of food points
     * @param newPrestigePoints the updated amount of prestige points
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
     * Sends a pong response to the client.
     */
    @Override
    public void updatePong() {
        safeCall(() -> {
            try {
                callback.onPong();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that its connection has been accepted.
     *
     * @param totem the totem assigned to the connected player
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
     * Notifies the client that a new player has joined.
     *
     * @param totemDTO the DTO representing the new player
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
     * Notifies the client that a player's state has changed.
     *
     * @param totemDTO the DTO representing the player whose state changed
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
     * Notifies the client that the effects of an event card have been applied.
     *
     * @param eventEffects the list of effects produced by the event
     * @param eventCardDTO the DTO representing the applied event card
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

    /**
     * Notifies the client that the player turn order has changed.
     *
     * @param playerTurns the updated list describing the player turn order
     */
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
     * Sends a game-related error to the client.
     *
     * @param error the game exception to send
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
     * Indicates whether this connection has been marked as closed.
     *
     * @return {@code true} if the connection is closed, {@code false} otherwise
     */
    @Override
    public Boolean isClosed() {
        return closed;
    }

    /**
     * Marks this RMI connection as closed so no further callbacks are invoked.
     */
    @Override
    public void close() {
        closed = true;
    }

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the DTO representing the reconnected player
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        safeCall(() -> {
            try {
                callback.updatePlayerReconnected(totemDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that a player has disconnected.
     *
     * @param totemDTO the DTO representing the disconnected player
     * @param currentGamePhase the game phase active when the disconnection occurred
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase currentGamePhase) {
        safeCall(() -> {
            try {
                callback.updatePlayerDisconnected(totemDTO, currentGamePhase);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that the server is waiting for the player's reconnection.
     */
    @Override
    public void updatePlayerWaitingForReconnecting() {
        safeCall(() -> {
            try {
                callback.onReconnectionWaiting();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Notifies the client that the player has been activated after reconnection.
     *
     * <p>The update includes the current game state so that the client can restore
     * its local view of the game.</p>
     *
     * @param gameStateDTO the current game state
     * @param totem the totem of the activated player
     */
    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem) {
        safeCall(() -> {
            try {
                callback.onPlayerActivated(totem, gameStateDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

/**
 * TCP-based implementation of {@link IConnection}.
 *
 * <p>This connection adapter sends server updates to a client connected through a
 * TCP socket. Each update method creates the appropriate {@link ServerMessage},
 * serializes it to JSON through {@link ServerUpdateMapper} and writes it to the
 * socket output stream using the configured {@link PrintWriter}.</p>
 *
 * <p>Writes are synchronized per socket stream and checked via {@link PrintWriter#checkError()};
 * if writing fails, the connection is marked as broken and an exception is raised so callers can
 * handle disconnection. Calling {@link #close()} marks the connection closed and closes the
 * underlying socket.</p>
 */
public class TCPConnection implements IConnection {
    private final Socket socket;
    private final PrintWriter out;
    private final Object writeLock = new Object();
    private volatile boolean broken = false;

    /**
     * Creates a new TCP connection adapter.
     *
     * @param socket the socket connected to the client
     * @param out the writer used to send serialized server messages to the client
     */
    public TCPConnection(Socket socket, PrintWriter out) {
        this.socket = socket;
        this.out = out;
    }

    /**
     * Serializes and writes a server message to the client socket, failing fast if the
     * connection is already closed or a write error occurs.
     *
     * @param message the server message to send
     * @throws IllegalStateException if the connection is closed or writing fails
     */
    private void sendMessage(ServerMessage message) {
        if (isClosed()) {
            throw new IllegalStateException("TCP connection is closed");
        }
        String json = ServerUpdateMapper.convertServerMessage(message);
        synchronized (writeLock) {
            out.println(json);
            out.flush();
            if (out.checkError()) {
                broken = true;
                throw new IllegalStateException("TCP socket write failed");
            }
        }
    }

    /**
     * Sends the initial game state to the client when the game starts.
     *
     * @param gameStateDTO the DTO containing the initial game state
     */
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        sendMessage(new StartGameUpdate(gameStateDTO));
    }

    /**
     * Notifies the client that a totem has been placed in a specific position.
     *
     * @param totemDTO the DTO representing the positioned totem
     * @param position the position assigned to the totem
     */
    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        sendMessage(new SetPositionUpdate(position, totemDTO));
    }

    /**
     * Sends the end-of-round game state to the client.
     *
     * @param gameStateDTO the DTO containing the game state at the end of the round
     * @param roundNumber the number of the round that has ended
     */
    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        sendMessage(new RoundEndedUpdate(gameStateDTO, roundNumber));
    }

    /**
     * Sends the final scoring results to the client.
     *
     * @param scoringResultsDTO the DTO containing the final scoring results
     */
    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        sendMessage(new EndGameScoringUpdate(scoringResultsDTO));
    }

    /**
     * Notifies the client that a player must choose one or more cards.
     *
     * @param totemDTO the DTO representing the player involved in the choice
     * @param cardDTOList the list of cards available for the choice
     * @param newFoodPoints the updated amount of food points
     * @param newPrestigePoints the updated amount of prestige points
     */
    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints) {
        sendMessage(new ChooseCardUpdate(cardDTOList, totemDTO, newFoodPoints, newPrestigePoints));
    }

    /**
     * Notifies the client that a new player has joined the game.
     *
     * @param totemDTO the DTO representing the newly connected player
     */
    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        sendMessage(new NewPlayerConnectedUpdate(totemDTO));
    }

    /**
     * Notifies the client that a player's state has changed.
     *
     * @param totemDTO the DTO representing the player whose state changed
     * @param playerState the new player state
     */
    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        sendMessage(new NewPlayerStateUpdate(playerState, totemDTO));
    }

    /**
     * Notifies the client that the effects of an event card have been applied.
     *
     * @param eventEffects the list of effects produced by the event
     * @param event the DTO representing the applied event card
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        sendMessage(new EventEffectUpdate(event, eventEffects));
    }

    /**
     * Notifies the client that the player turn order has changed.
     *
     * @param playerTurns the updated list describing the player turn order
     */
    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        sendMessage(new NewPlayerTurnUpdate(playerTurns));
    }

    /**
     * Sends a game-related error to the client.
     *
     * @param error the game exception to send
     */
    @Override
    public void updateError(GameException error) {
        sendMessage(new ErrorGameMessage(error));
    }

    /**
     * Notifies the client that the server is waiting for the player's reconnection.
     */
    @Override
    public void updatePlayerWaitingForReconnecting() {
        sendMessage(new ReconnectionWaitingUpdate());
    }

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the DTO representing the reconnected player
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        sendMessage(new PlayerReconnectedUpdate(totemDTO));
    }

    /**
     * Notifies the client that a player has disconnected.
     *
     * @param totemDTO the DTO representing the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        sendMessage(new PlayerDisconnectedUpdate(totemDTO, gamePhase));
    }

    /**
     * Indicates whether the underlying socket is closed or encountered a write error.
     *
     * @return {@code true} if the socket is closed or broken, {@code false} otherwise
     */
    @Override
    public Boolean isClosed() {
        return broken || socket == null || socket.isClosed() || socket.isOutputShutdown();
    }

    /**
     * Closes the underlying client socket.
     */
    @Override
    public void close() {
        broken = true;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * Notifies the client that its connection has been accepted.
     *
     * @param totem the totem assigned to the connected player
     */
    @Override
    public void updateAcceptedConnection(Totem totem) {
        sendMessage(new AcceptedConnectionUpdate(totem));
        System.out.println("Accepted connection for player: "
                + totem.getPlayerName() + " [" + totem.getColor() + "]");
    }

    /**
     * Sends a pong response to the client.
     */
    @Override
    public void updatePong() {
        sendMessage(new Pong());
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
        sendMessage(new ReconnectionAcceptedUpdate(totem, gameStateDTO));
    }
}
package it.polimi.ingsw.am38.client.network.socket;

import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.ClientRequestMapper;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Socket-based implementation of {@link IConnectionToServer}.
 *
 * <p>This class sends client requests to the server through a TCP socket. Each request
 * is represented as a {@link ClientMessage}, serialized to JSON through
 * {@link ClientRequestMapper}, and written to the socket output stream.</p>
 *
 * <p>The class also starts a dedicated {@link SocketListener} thread that reads server
 * messages from the socket input stream and enqueues them into a {@link MessageServerQueue}
 * for client-side processing.</p>
 *
 * <p>Write operations and connection closing are synchronized on an internal lock to
 * avoid concurrent access to socket resources.</p>
 */
public class SocketConnectionHandler implements IConnectionToServer {
    private final Socket socket;
    private final BufferedWriter out;
    private final BufferedReader in;
    private final Thread listenerThread;

    private final Object lock = new Object();
    private volatile boolean closed = false;

    /**
     * Creates a new socket connection handler.
     *
     * <p>The constructor initializes UTF-8 input and output streams from the provided
     * socket, creates a {@link SocketListener} and starts it in a daemon thread.</p>
     *
     * @param socket the socket connected to the server
     * @param handler the queue used to store messages received from the server
     * @param view the client view notified by the socket listener when needed
     * @throws RuntimeException if the socket streams or listener cannot be initialized
     */
    public SocketConnectionHandler(Socket socket, MessageServerQueue handler, IView view) {
        try {
            this.socket = socket;
            this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.listenerThread = new Thread(new SocketListener(in, handler, this, view), "SocketListener");
            this.listenerThread.setDaemon(true);
            this.listenerThread.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Serializes and sends a client message to the server.
     *
     * <p>If the connection is already closed, a {@link RuntimeException} is thrown.
     * If an I/O error occurs while writing the message, the connection is marked as
     * closed and the error is wrapped in a {@link RuntimeException}.</p>
     *
     * @param message the client message to send
     * @throws RuntimeException if the connection is closed or the message cannot be sent
     */
    private void send(ClientMessage message) {
        synchronized (lock) {
            if (closed || socket.isClosed()) {
                throw new RuntimeException("Connection already closed");
            }

            try {
                String json = ClientRequestMapper.convertClientRequest(message);
                out.write(json);
                out.newLine();
                out.flush();
            } catch (IOException e) {
                closed = true;
                throw new RuntimeException("Socket message sending error", e);
            } catch (Exception e) {
                throw new RuntimeException("Socket message sending error", e);
            }
        }
    }

    /**
     * Indicates whether this connection handler has been closed.
     *
     * @return {@code true} if the connection is closed, {@code false} otherwise
     */
    public boolean isClosed() {
        return closed || socket.isClosed();
    }

    /**
     * Closes this socket connection handler.
     *
     * <p>The method marks the handler as closed, interrupts the listener thread if it
     * is still alive, closes the input and output streams, and finally closes the
     * underlying socket if it is still open. Calling this method multiple times is safe.</p>
     */
    public void close() {
        synchronized (lock) {
            if (closed) {
                return;
            }
            closed = true;

            try {
                if (listenerThread != null && listenerThread.isAlive()) {
                    listenerThread.interrupt();
                }
            } catch (Exception ignored) {
            }

            try {
                if (out != null) {
                    out.close();
                }
            } catch (IOException ignored) {
            }

            try {
                if (in != null) {
                    in.close();
                }
            } catch (IOException ignored) {
            }

            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Requests the list of available game lobbies from the server.
     */
    @Override
    public void showGames() {
        send(new ShowGameLobbyMessage());
    }

    /**
     * Selects the lobby game identified by the specified name.
     *
     * @param gameName the name of the lobby game to select
     * @throws ConnectionException if the server rejects the lobby selection request
     */
    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException {
        send(new SelectLobbyGameMessage(gameName));
    }

    /**
     * Requests the addition of a player to the selected lobby.
     *
     * @param color the color chosen by the player
     * @param name the name chosen by the player
     */
    @Override
    public void addPlayer(ColorType color, String name) {
        send(new AddPlayerMessage(color, name));
    }

    /**
     * Notifies the server that the player is ready to play.
     *
     * @throws ConnectionException if the server rejects the ready-to-play request
     */
    @Override
    public void readyToPlay() throws ConnectionException {
        send(new ReadyToPlayMessage());
    }

    /**
     * Sends the selected player position to the server.
     *
     * @param position the selected position
     */
    @Override
    public void setPosition(Integer position) {
        send(new SetPositionMessage(position));
    }

    /**
     * Sends the cards chosen by the player to the server.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuilding the selected building cards
     */
    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
        send(new ChooseCardMessage(selectedCharacters, selectedBuilding));
    }

    /**
     * Sends a ping message to the server.
     *
     * @throws PingException if the ping cannot be sent because the socket connection failed
     */
    @Override
    public void ping() {
        try {
            send(new Ping());
        } catch (RuntimeException e) {
            throw new PingException(e.getMessage());
        }
    }

    /**
     * Requests the creation of a new game lobby on the server.
     *
     * @param gameParameters the parameters of the lobby to create
     */
    @Override
    public void addNewGameLobby(GameParameters gameParameters) {
        send(new AddNewGameLobbyMessage(gameParameters));
    }

    /**
     * Requests reconnection to a game.
     *
     * @param totem the totem identifying the reconnecting player
     * @param gameId the identifier of the game lobby
     */
    @Override
    public void reconnect(Totem totem, String gameId) {
        send(new ReconnectMessage(gameId, totem));
    }

    /**
     * Requests the list of players currently present in the selected lobby.
     */
    @Override
    public void showPlayersInLobby() {
        send(new ShowPlayerInLobbyMessage());
    }

    /**
     * Requests disconnection from the current game or lobby.
     *
     * <p>If the connection is already closed, the method returns without sending any
     * message. Sending errors are ignored because the operation is part of the
     * disconnection flow.</p>
     */
    @Override
    public void disconnectFromPlay() {
        if (closed || socket.isClosed()) {
            return;
        }
        try {
            send(new QuitFromGameMessage());
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * Requests leaderboard results from the server.
     *
     * @param numOfPlayer the maximum number of leaderboard entries to retrieve
     */
    @Override
    public void showLeaderBoard(Integer numOfPlayer) {
        send(new DBScoringMessage(numOfPlayer));
    }
}
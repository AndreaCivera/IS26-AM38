package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.game.gamevent.event.*;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.servermessage.GameLobbyListUpdate;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class SocketClientHandler implements Runnable {

    private final Map<Class<?>, HandleClientTCPMessageMethod<?>> handleMap;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;

    private LobbyGame lobbyGame;
    private Totem totem;

    public SocketClientHandler(Socket socket) throws Exception {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        this.handleMap = new HashMap<>();
        initHandlers();

        this.totem = null;
        this.lobbyGame = null;

        // invio lista lobby disponibili
        ServerMessage msg = new GameLobbyListUpdate(LobbyGameManager.getAllGamesAsList());
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    // =========================
    // MAIN LOOP
    // =========================

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {

                try {
                    ClientMessage clientMessage =
                            mapper.readValue(msg, ClientMessage.class);

                    dispatch(clientMessage);

                } catch (ConnectionException e) {
                    handleConnectionError(e);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            cleanup();
        }
    }

    // =========================
    // INIT HANDLERS
    // =========================

    private void initHandlers() {

        handleMap.put(AddPlayerMessage.class,
                (HandleClientTCPMessageMethod<AddPlayerMessage>) this::handleAddPlayer);

        handleMap.put(ReadyToPlayMessage.class,
                (HandleClientTCPMessageMethod<ReadyToPlayMessage>) this::handleReady);

        handleMap.put(Ping.class,
                (HandleClientTCPMessageMethod<Ping>) this::handlePing);

        handleMap.put(SetPositionMessage.class,
                (HandleClientTCPMessageMethod<SetPositionMessage>) this::handleSetPosition);

        handleMap.put(ChooseCardMessage.class,
                (HandleClientTCPMessageMethod<ChooseCardMessage>) this::handleChooseCard);

        handleMap.put(SelectLobbyGameMessage.class,
                (HandleClientTCPMessageMethod<SelectLobbyGameMessage>) this::handleSelectLobby);
    }

    // =========================
    // HANDLERS → EVENTI
    // =========================

    private void handleAddPlayer(AddPlayerMessage msg) {
        checkLobby();

        lobbyGame.addGameEvent(
                new AddSocketPlayer(
                        msg.getColor(),
                        msg.getPlayerName(),
                        this
                )
        );
    }

    private void handleReady(ReadyToPlayMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ReadyToPlay(totem)
        );
    }

    private void handlePing(Ping ping) {
        if (totem != null && lobbyGame != null) {
            lobbyGame.addGameEvent(
                    new PingEvent(totem)
            );
        }
    }

    private void handleSetPosition(SetPositionMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new SetPosition(totem, msg.getPosition())
        );
    }

    private void handleChooseCard(ChooseCardMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ChooseCard(
                        totem,
                        msg.getCharacterCard(),
                        msg.getBuildingCard()
                )
        );
    }

    // =========================
    // BOOTSTRAP LOBBY (unico diretto)
    // =========================

    private void handleSelectLobby(SelectLobbyGameMessage msg) {

        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }

        LobbyGame lobby = LobbyGameManager.getGameById(msg.getLobbyId());

        lobby.addGameEvent(new ConnectSocketPlayer(this)); // OK: bootstrap
    }

    // =========================
    // DISPATCH
    // =========================

    @SuppressWarnings("unchecked")
    private <T extends ClientMessage> void dispatch(T message) throws Exception {

        HandleClientTCPMessageMethod<T> handler =
                (HandleClientTCPMessageMethod<T>) handleMap.get(message.getClass());

        if (handler != null) {
            handler.handle(message);
        } else {
            System.out.println("[WARN] No handler for "
                    + message.getClass().getSimpleName());
        }
    }

    // =========================
    // UTILS
    // =========================

    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    private void checkPlayer() {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    private void cleanup() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("[Socket] Closed: " + totem);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // CALLBACK DAL COORDINATOR
    // =========================

    public synchronized void acceptConnection(Totem totem) {
        this.totem = totem;
    }

    public synchronized void acceptLobby(LobbyGame lobbyGame) {
        this.lobbyGame = lobbyGame;
    }

    // =========================
    // ERROR HANDLING
    // =========================

    private void handleConnectionError(ConnectionException e) {
        ServerMessage msg = new ErrorConnectionMessage(e);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    // =========================
    // GETTER
    // =========================

    public Socket getSocket() {
        return socket;
    }
}
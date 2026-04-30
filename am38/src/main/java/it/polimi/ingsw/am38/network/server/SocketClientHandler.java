package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ChooseCard;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ReadyToPlay;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.SetPosition;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.ServerUpdateMapper;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ErrorConnectionMessage;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class SocketClientHandler implements Runnable {
    private final Map<Class<?>, HandleClientTCPMessageMethod<?>> handleMap;
    private final BufferedReader in;
    private final LobbyGame lobbyGame;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;
    private final PrintWriter out;
    private Totem totem;
    private EventQueue eventQueue;

    public SocketClientHandler(Socket socket, LobbyGame lobbyGame) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.socket = socket;
        this.handleMap = new HashMap<>();
        initHandlers();

        this.totem = null;
        this.lobbyGame = lobbyGame;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ClientMessage clientMessage = mapper.readValue(msg, ClientMessage.class);
                    dispatch(clientMessage);
                }
                catch (ConnectionException e) {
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

    private void initHandlers() {
        handleMap.put(AddPlayerMessage.class,
                (HandleClientTCPMessageMethod<AddPlayerMessage>) this::handleAddPlayer);

        handleMap.put(ReadyToPlayMessage.class,
                (HandleClientTCPMessageMethod<ReadyToPlayMessage>) this::handlePlayerReady);

        handleMap.put(Ping.class,
                (HandleClientTCPMessageMethod<Ping>) this::handlePing);

        handleMap.put(SetPositionMessage.class,
                (HandleClientTCPMessageMethod<SetPositionMessage>) this::handleSetPosition);

        handleMap.put(ChooseCardMessage.class,
                (HandleClientTCPMessageMethod<ChooseCardMessage>) this::handleChooseCard);
    }

    private void handleAddPlayer(AddPlayerMessage addPlayerNetworkMessage){
        if(totem == null || eventQueue == null){
            lobbyGame.addPlayer(addPlayerNetworkMessage.getColor(), addPlayerNetworkMessage.getPlayerName(), this);
        }
        else{
            throw new ConnectionException("Player Already Connected", ConnectionErrorType.PLAYER_ALREADY_CONNECTED);
        }
    }

    // TODO finire la parte di ping
    private void handlePing(Ping ping){
        lobbyGame.playerConnectionAlive(totem);
    }

    private void handleSetPosition(SetPositionMessage positionMessage){
        if(totem == null || eventQueue == null){
            throw new ConnectionException("Player Not In Game Lobby", ConnectionErrorType.PLAYER_NOT_IN_GAME);
        }
        eventQueue.enqueue(new SetPosition(totem, positionMessage.getPosition()));
    }

    private void handleChooseCard(ChooseCardMessage chooseCardMessage){
        if(totem == null || eventQueue == null){
            throw new ConnectionException("Player Not In Game Lobby", ConnectionErrorType.PLAYER_NOT_IN_GAME);
        }
        eventQueue.enqueue(new ChooseCard(totem, chooseCardMessage.getCardIds()));
    }

    private void handlePlayerReady(ReadyToPlayMessage readyToPlayMessage){
        eventQueue.enqueue(new ReadyToPlay(totem));
    }

    @SuppressWarnings("unchecked")
    private <T extends ClientMessage> void dispatch(T message) throws Exception {

        HandleClientTCPMessageMethod<T> handler =
                (HandleClientTCPMessageMethod<T>) handleMap.get(message.getClass());

        if (handler != null) {
            handler.handle(message);
        } else {
            System.out.println("Nessun handler per " + message.getClass().getSimpleName());
        }
    }

    private void cleanup() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("Connessione chiusa: " + totem);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Socket getSocket() {
        return socket;
    }

    public synchronized void acceptConnection(EventQueue eventQueue, Totem totem){
        this.eventQueue = eventQueue;
        this.totem = totem;
    }

    private void handleConnectionError(ConnectionException exception){
        ServerMessage message = new ErrorConnectionMessage(exception);

        String json = ServerUpdateMapper.convertServerMessage(message);
        out.println(json);
    }
}


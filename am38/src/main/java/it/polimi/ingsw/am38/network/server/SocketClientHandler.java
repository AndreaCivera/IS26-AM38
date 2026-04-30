package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ChooseCard;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ReadyToPlay;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.SetPosition;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ErrorConnectionMessage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class SocketClientHandler implements Runnable {
    private final Map<Class<?>, HandleClientTCPMessageMethod<?>> handleMap;
    private final BufferedReader in;
    private final EventQueue eventQueue;
    private final SessionManager sessionManager;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;
    private final PrintWriter out;
    private Totem totem;

    public SocketClientHandler(Socket socket, EventQueue eventQueue, SessionManager sessionManager) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.eventQueue = eventQueue;
        this.sessionManager = sessionManager;
        this.socket = socket;
        this.handleMap = new HashMap<>();
        initHandlers();
        this.totem = null;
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
                catch (Exception e) {
                    e.printStackTrace();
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

    private void handleAddPlayer(AddPlayerMessage addPlayerNetworkMessage) throws Exception{
        if(totem == null){
            ColorType colorType = addPlayerNetworkMessage.getColor();
            String playerName = addPlayerNetworkMessage.getPlayerName();
            if (!sessionManager.isAlreadyChosen(colorType, playerName)) {
                this.totem = new Totem(playerName, colorType);
                sessionManager.addPlayer(totem,new PlayerSession(totem, new TCPConnection(this.socket,new PrintWriter(socket.getOutputStream(), true))));
                sessionManager.getPlayerSession(totem).markClientAlive();
            }
            else{
                ConnectionException exception = new ConnectionException("You are already chosen, please reconnect", ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
                ErrorConnectionMessage message = new ErrorConnectionMessage(exception);

                out.println(mapper.writeValueAsString(message));
                socket.close();
            }
        }
        else{
            ConnectionException exception = new ConnectionException("Player Already Connected", ConnectionErrorType.PLAYER_ALREADY_CONNECTED);
            ErrorConnectionMessage message = new ErrorConnectionMessage(exception);

            out.println(mapper.writeValueAsString(message));
        }
    }

    private void handlePing(Ping ping) throws Exception{
        if(totem != null){
            sessionManager.getPlayerSession(totem).markClientAlive();
        }
        else{
            throw new Exception("Player Not Found In Game Session");
        }
    }

    private void handleSetPosition(SetPositionMessage positionMessage){
        eventQueue.enqueue(new SetPosition(totem, positionMessage.getPosition()));
    }

    private void handleChooseCard(ChooseCardMessage chooseCardMessage){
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
}


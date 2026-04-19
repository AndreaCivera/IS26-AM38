package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.core.ConnectionRegistry;
import it.polimi.ingsw.am38.network.core.IClientConnection;
import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.ObjectInputStream;

public class SocketClientReader implements Runnable {
    private BufferedReader in;
    private ServerMessageDispatcher dispatcher;
    private IClientConnection connection;
    private ConnectionRegistry registry;
    private Totem playerTotem;

    public SocketClientReader(BufferedReader in, ServerMessageDispatcher dispatcher, SocketClientConnection connection, ConnectionRegistry registry) {
        this.in = in;
        this.dispatcher = dispatcher;
        this.connection = connection;
        this.registry = registry;
    }

    public void setTotem(Totem playerTotem) {
        if (this.playerTotem == null) {
            this.playerTotem = playerTotem;
        }
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                dispatcher.dispatch(line);
            }
        } catch (IOException ignored) {
        } finally {
            connection.close();
            registry.unregister(playerTotem);
        }
    }
}

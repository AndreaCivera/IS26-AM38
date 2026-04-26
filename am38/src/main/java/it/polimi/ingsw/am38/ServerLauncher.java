package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.network.server.ServerBootstrap;

public class ServerLauncher {
    public static void main(String[] args) {
        try {
            MessageQueue messageQueue = new MessageQueue();
            SessionManager sessionManager = new SessionManager(messageQueue);

            ServerBootstrap.start(messageQueue, sessionManager);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

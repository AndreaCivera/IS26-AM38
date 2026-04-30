package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.server.ServerBootstrap;

public class ServerLauncher {
    public static void main(String[] args) {
        try {
            EventQueue eventQueue = new EventQueue();
            SessionManager sessionManager = new SessionManager(eventQueue);

            ServerBootstrap.start(eventQueue, sessionManager);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

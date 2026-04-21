package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.request.ClientMessageHandler;
import it.polimi.ingsw.am38.network.request.tcp.TcpClientHandler;

import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer {

    private final int port;
    private final SessionManager sessionManager;
    private final ClientMessageHandler messageHandler;

    public TCPServer(int port,
                     SessionManager sessionManager,
                     ClientMessageHandler messageHandler) {
        this.port = port;
        this.sessionManager = sessionManager;
        this.messageHandler = messageHandler;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server TCP avviato sulla porta " + port);
            while (true) {
                Socket socket = serverSocket.accept();

                TcpClientHandler handler = new TcpClientHandler(socket,  messageHandler, sessionManager);
                handler.run();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

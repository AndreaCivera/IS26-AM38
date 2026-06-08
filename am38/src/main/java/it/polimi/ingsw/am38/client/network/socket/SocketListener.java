package it.polimi.ingsw.am38.client.network.socket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

import java.io.BufferedReader;

public class SocketListener implements Runnable {

    private final BufferedReader in;
    private final MessageServerQueue handler;
    private final SocketConnectionHandler connectionHandler;
    private final IView view;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    public SocketListener(BufferedReader in, MessageServerQueue handler, SocketConnectionHandler connectionHandler, IView view) {
        this.in = in;
        this.handler = handler;
        this.connectionHandler = connectionHandler;
        this.view = view;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ServerMessage serverMessage = objectMapper.readValue(msg, ServerMessage.class);
                    handler.enqueue(serverMessage);

                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                    System.out.println("[WARN] Invalid message received");
                }
            }

            System.out.println("[INFO] Server disconnected");
            connectionHandler.close();

        } catch (java.net.SocketException e) {
            if ("Socket closed".equals(e.getMessage())) {
                System.out.println("[INFO] Connection closed");
            } else {
                System.out.println("[ERROR] Socket problem: " + e.getMessage());
                view.onSocketConnectionError();
                connectionHandler.close();
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
            e.printStackTrace();
            connectionHandler.close();
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {}
        }
    }
}

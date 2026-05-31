package it.polimi.ingsw.am38.client.network.socket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

import java.io.BufferedReader;

public class SocketListener implements Runnable {

    private final BufferedReader in;
    private final MessageServerQueue handler;
    private final ObjectMapper mapper = new ObjectMapper();

    public SocketListener(BufferedReader in,
                          MessageServerQueue handler) {
        this.in = in;
        this.handler = handler;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ServerMessage serverMessage = mapper.readValue(msg, ServerMessage.class);
                    handler.enqueue(serverMessage);

                } catch (JsonProcessingException e) {
                    System.out.println("[WARN] Invalid message received");
                }
            }

            System.out.println("[INFO] Server disconnected");

        } catch (java.net.SocketException e) {
            if ("Socket closed".equals(e.getMessage())) {
                System.out.println("[INFO] Connection closed");
            } else {
                System.out.println("[ERROR] Socket problem: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {}
        }
    }
}

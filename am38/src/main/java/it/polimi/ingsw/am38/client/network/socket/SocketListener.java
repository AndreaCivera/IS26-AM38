package it.polimi.ingsw.am38.client.network.socket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

import java.io.BufferedReader;

/**
 * Listens for server messages received through a socket connection.
 *
 * <p>This class continuously reads JSON messages from a {@link BufferedReader},
 * deserializes them into {@link ServerMessage} instances and enqueues them into a
 * {@link MessageServerQueue} for client-side processing.</p>
 *
 * <p>If the server closes the connection or a socket error occurs, the associated
 * {@link SocketConnectionHandler} is closed. Socket errors that are not caused by
 * an intentional socket closure are also reported to the view.</p>
 */
public class SocketListener implements Runnable {

    private final BufferedReader in;
    private final MessageServerQueue handler;
    private final SocketConnectionHandler connectionHandler;
    private final IView view;

    /**
     * Object mapper used to deserialize server messages from JSON.
     *
     * <p>The mapper registers {@link JavaTimeModule} to support Java time types and
     * disables timestamp serialization for date-time values.</p>
     */
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * Creates a new socket listener.
     *
     * @param in the reader used to receive messages from the socket
     * @param handler the queue where deserialized server messages are inserted
     * @param connectionHandler the socket connection handler associated with this listener
     * @param view the view notified when a socket connection error occurs
     */
    public SocketListener(BufferedReader in, MessageServerQueue handler, SocketConnectionHandler connectionHandler, IView view) {
        this.in = in;
        this.handler = handler;
        this.connectionHandler = connectionHandler;
        this.view = view;
    }

    /**
     * Runs the socket listening loop.
     *
     * <p>The method reads one line at a time from the socket input stream. Each line is
     * interpreted as a JSON representation of a {@link ServerMessage}. Valid messages
     * are enqueued for later processing, while malformed messages are ignored after
     * printing a warning.</p>
     *
     * <p>When the server disconnects, the connection handler is closed. If a socket
     * exception occurs because the socket was already closed, the method logs the
     * normal closure. Other socket errors are reported to the view before closing the
     * connection handler.</p>
     */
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
            } catch (Exception ignored) {
            }
        }
    }
}
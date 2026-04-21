package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

public class TcpClientReceiver implements Runnable {

    private final BufferedReader in;
    private final Consumer<ClientMessage> onMessage;
    private final Consumer<Exception> onError;
    private volatile boolean running = true;

    public TcpClientReceiver(BufferedReader in,
                             Consumer<ClientMessage> onMessage,
                             Consumer<Exception> onError) {
        this.in = Objects.requireNonNull(in);
        this.onMessage = Objects.requireNonNull(onMessage);
        this.onError = Objects.requireNonNull(onError);
    }

    @Override
    public void run() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                if (line.isBlank()) continue;

                try{
                    ClientMessage msg = ServerMessageDispatcher.dispatch(line);
                    onMessage.accept(msg);

                } catch (InvalidFormatActionException e) {}
            }
        } catch (Exception e) {
            if (running) onError.accept(e);
        } finally {
            running = false;
            try {
                in.close();
            } catch (IOException ignored) { }
        }
    }

    public void stop() {
        running = false;
        try {
            in.close(); // sblocca readLine()
        } catch (IOException ignored) { }
    }

    public boolean isRunning() {
        return running;
    }
}

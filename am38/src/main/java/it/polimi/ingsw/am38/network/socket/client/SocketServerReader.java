package it.polimi.ingsw.am38.network.socket.client;

import it.polimi.ingsw.am38.network.api.IVirtualView;

import java.io.BufferedReader;
import java.io.IOException;

public class SocketServerReader implements Runnable {
    private BufferedReader in;
    private IVirtualView virtualView;


    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                virtualView.updateView(line);
            }
        } catch (IOException ignored) {
        } finally {
            //TODO
        }
    }
}

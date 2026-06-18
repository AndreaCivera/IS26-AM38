package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.network.server.ServerBootstrap;

/**
 * Entry point used to start the server application.
 *
 * <p>This class delegates the server initialization to {@link ServerBootstrap}.
 * If startup fails, the exception stack trace is printed to standard error.</p>
 */
public class ServerLauncher {

    /**
     * Starts the server application.
     *
     * @param args command-line arguments; currently not used
     */
    public static void main(String[] args) {
        try {
            ServerBootstrap.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
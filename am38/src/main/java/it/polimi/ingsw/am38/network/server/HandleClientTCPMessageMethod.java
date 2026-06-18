package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.message.ClientMessage;

/**
 * Represents a handler method for a specific type of TCP client message.
 *
 * <p>This functional interface is used by the socket client handling logic to
 * associate each {@link ClientMessage} subtype with the method responsible for
 * processing it.</p>
 *
 * @param <T> the type of client message handled by this method
 */
@FunctionalInterface
public interface HandleClientTCPMessageMethod<T extends ClientMessage> {

    /**
     * Handles the specified client message.
     *
     * @param message the client message to handle
     * @throws Exception if an error occurs while processing the message
     */
    void handle(T message) throws Exception;
}
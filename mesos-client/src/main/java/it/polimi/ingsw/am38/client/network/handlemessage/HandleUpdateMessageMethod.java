package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

/**
 * Represents a handler method for a specific type of server message.
 *
 * <p>This functional interface is used by the client update handling logic to
 * associate each {@link ServerMessage} subtype with the method responsible for
 * processing it.</p>
 *
 * @param <T> the type of server message handled by this method
 */
@FunctionalInterface
public interface HandleUpdateMessageMethod<T extends ServerMessage> {

    /**
     * Handles the specified server message.
     *
     * @param message the server message to handle
     */
    void handle(T message);
}
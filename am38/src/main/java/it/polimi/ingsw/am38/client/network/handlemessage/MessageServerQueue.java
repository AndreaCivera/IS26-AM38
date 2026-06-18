package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe queue used to store server messages received by the client.
 *
 * <p>This class wraps a {@link LinkedBlockingQueue} and provides simple operations
 * to enqueue and retrieve {@link ServerMessage} instances. It is used by the client
 * networking layer to buffer messages received from the server before they are
 * processed by the update handler.</p>
 *
 * <p>The backing queue is unbounded, so adding a message normally does not block.
 * Retrieving a message through {@link #take()} blocks until a message becomes
 * available.</p>
 */
public class MessageServerQueue {
    private final BlockingQueue<ServerMessage> queue = new LinkedBlockingQueue<>();

    /**
     * Adds the specified server message to the queue.
     *
     * @param msg the server message to enqueue
     * @throws NullPointerException if {@code msg} is {@code null}
     * @throws IllegalStateException if the message cannot be added to the queue
     */
    public void enqueue(ServerMessage msg) {
        queue.add(msg);
    }

    /**
     * Retrieves and removes the next available server message from the queue.
     *
     * <p>If no message is available, the calling thread waits until one is inserted.</p>
     *
     * @return the next available server message
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    public ServerMessage take() throws InterruptedException {
        return queue.take();
    }
}
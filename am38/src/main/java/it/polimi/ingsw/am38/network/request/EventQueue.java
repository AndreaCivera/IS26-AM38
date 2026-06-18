package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.network.gamevent.event.GameEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe queue used to store game events produced by clients.
 *
 * <p>This class wraps a {@link LinkedBlockingQueue} and provides methods to enqueue
 * and retrieve {@link GameEvent} instances. It is used by the server-side event
 * processing pipeline to buffer client events before they are handled by the game
 * logic.</p>
 *
 * <p>The backing queue is unbounded, so adding an event normally does not block.
 * Retrieving an event through {@link #take()} blocks until an event becomes available.</p>
 */
public class EventQueue {
    /**
     * Blocking queue that stores received game events.
     */
    private final BlockingQueue<GameEvent> queue = new LinkedBlockingQueue<>();

    /**
     * Adds the specified game event to the queue.
     *
     * @param msg the game event to enqueue
     * @throws NullPointerException if {@code msg} is {@code null}
     * @throws IllegalStateException if the event cannot be added to the queue
     */
    public void enqueue(GameEvent msg) {
        queue.add(msg);
    }

    /**
     * Retrieves and removes the next available game event from the queue.
     *
     * <p>If no event is available, the calling thread waits until one is inserted.</p>
     *
     * @return the next available game event
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    public GameEvent take() throws InterruptedException {
        return queue.take();
    }
}
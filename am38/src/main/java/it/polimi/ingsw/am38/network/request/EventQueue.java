package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.network.gamevent.event.GameEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe queue for game events produced by clients.
 *
 * <p>This class wraps a {@link LinkedBlockingQueue} and provides simple operations
 * to enqueue and retrieve {@link GameEvent} instances. It is used by the server-side
 * event processing pipeline to buffer incoming client events before they are handled
 * by game logic.</p>
 *
 * <p>Note: the backing queue is unbounded, therefore {@link #enqueue(GameEvent)}
 * will normally not block. {@link #take()} blocks the caller until an event is available.</p>
 */
public class EventQueue {
    /**
     * Backing blocking queue that stores {@link GameEvent} instances.
     */
    private final BlockingQueue<GameEvent> queue = new LinkedBlockingQueue<>();

    /**
     * Adds a game event to the queue.
     *
     * @param msg the {@link GameEvent} to enqueue; must not be {@code null}
     * @throws NullPointerException if {@code msg} is {@code null}
     * @throws IllegalStateException if the queue cannot accept the element (rare for an unbounded queue)
     */
    public void enqueue(GameEvent msg) {
        queue.add(msg);
    }

    /**
     * Retrieves and removes the next event from the queue, waiting if necessary.
     *
     * @return the next available {@link GameEvent}
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    public GameEvent take() throws InterruptedException {
        return queue.take();
    }
}
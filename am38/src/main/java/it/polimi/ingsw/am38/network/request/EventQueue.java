package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.GameEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class EventQueue {
    private final BlockingQueue<GameEvent> queue = new LinkedBlockingQueue<>();

    public void enqueue(GameEvent msg) {
        queue.add(msg);
    }

    public GameEvent take() throws InterruptedException {
        return queue.take();
    }
}

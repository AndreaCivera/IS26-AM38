package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageQueue {

    private final BlockingQueue<ClientMessage> queue = new LinkedBlockingQueue<>();

    public void enqueue(ClientMessage msg) {
        queue.add(msg);
    }

    public ClientMessage take() throws InterruptedException {
        return queue.take();
    }
}

package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageQueue {

    private final BlockingQueue<ClientGameMessage> queue = new LinkedBlockingQueue<>();

    public void enqueue(ClientGameMessage msg) {
        queue.add(msg);
    }

    public ClientGameMessage take() throws InterruptedException {
        return queue.take();
    }
}

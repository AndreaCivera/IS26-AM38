package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageServerQueue {
    private final BlockingQueue<ServerMessage> queue = new LinkedBlockingQueue<>();

    public void enqueue(ServerMessage msg) {
        queue.add(msg);
    }

    public ServerMessage take() throws InterruptedException {
        return queue.take();
    }
}

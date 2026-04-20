package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

public class GameLoop implements Runnable {
    private final MessageQueue queue;
    private final IMessageReceiver clientActionApplier;

    public GameLoop(MessageQueue queue, IMessageReceiver clientActionApplier) {
        this.queue = queue;
        this.clientActionApplier = clientActionApplier;
    }

    @Override
    public void run() {
        while (true) {
            try {
                ClientMessage msg = queue.take();
                clientActionApplier.handle(msg);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}

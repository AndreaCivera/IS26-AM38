package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.ClientActionApplier;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

public class GameLoop implements Runnable {
    private final MessageQueue queue;
    private final IMessageReceiver clientActionApplier;
    private final GameConfiguration gameConfiguration;

    public GameLoop(MessageQueue queue, IVirtualView virtualView, GameConfiguration gameConfiguration) {
        this.queue = queue;
        this.clientActionApplier = new ClientActionApplier(virtualView);
        this.gameConfiguration = gameConfiguration;
    }

    @Override
    public void run() {
        clientActionApplier.startGame(gameConfiguration);
        while (true) {
            try {
                ClientGameMessage msg = queue.take();
                clientActionApplier.handle(msg);
            } catch (InterruptedException e) {
                break;
            }
            catch (GameException e) {
                e.printStackTrace();
            }
        }
    }
}

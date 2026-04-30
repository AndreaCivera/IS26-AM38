package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.request.IMessageReceiver;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.ClientActionApplier;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.GameEvent;

public class GameRoom extends Thread {
    private final EventQueue queue;
    private final IMessageReceiver clientActionApplier;
    private final GameConfiguration gameConfiguration;

    public GameRoom(EventQueue queue, IVirtualView virtualView, GameConfiguration gameConfiguration, SessionManager sessionManager) {
        this.queue = queue;
        this.clientActionApplier = new ClientActionApplier(virtualView, sessionManager);
        this.gameConfiguration = gameConfiguration;
    }

    @Override
    public void run() {
        clientActionApplier.startGame(gameConfiguration);
        while (true) {
            try {
                GameEvent msg = queue.take();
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

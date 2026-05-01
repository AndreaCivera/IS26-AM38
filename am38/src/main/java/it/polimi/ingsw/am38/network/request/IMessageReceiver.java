package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;

public interface IMessageReceiver {
    void handle(GameEvent message);
    void startGame(GameConfiguration gameConfiguration);
}

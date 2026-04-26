package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

public interface IMessageReceiver {
    void handle(ClientGameMessage message);
    void startGame(GameConfiguration gameConfiguration);
}

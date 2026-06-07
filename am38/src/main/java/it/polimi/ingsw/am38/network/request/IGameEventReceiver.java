package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerReconnected;
import it.polimi.ingsw.am38.network.gamevent.event.SetPosition;

public interface IGameEventReceiver {
    void handle(ChooseCard chooseCard);
    void handle(SetPosition setPosition);
    void startGame(GameConfiguration gameConfiguration);
    void handle(PlayerDisconnected playerDisconnected);
    void handle(PlayerReconnected playerReconnected);
}

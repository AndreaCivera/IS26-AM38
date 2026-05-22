package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.network.game.gamevent.event.*;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

public interface IGameEventReceiver {
    void handle(ChooseCard chooseCard);
    void handle(SetPosition setPosition);
    void startGame(GameConfiguration gameConfiguration);
    void handle(PlayerDisconnected playerDisconnected);
    void handle(PlayerReconnected playerReconnected);
}

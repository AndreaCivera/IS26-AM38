package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.network.game.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.game.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.game.gamevent.event.SetPosition;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;

public interface IGameEventReceiver {
    void handle(ChooseCard chooseCard);
    void handle(SetPosition setPosition);
    void startGame(GameConfiguration gameConfiguration);
    void handle(PlayerDisconnected playerDisconnected);
}

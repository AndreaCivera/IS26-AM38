package it.polimi.ingsw.am38.gui.lobby.controller;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;

public interface IView {
    void onNewPlayerConnected(VirtualTotem player);
    void onStartGame(int gameId);
}

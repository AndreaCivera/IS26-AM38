package it.polimi.ingsw.am38.guiAurorus.controller;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.guiAurorus.view.LobbyView;
import javafx.application.Platform;

public class LobbyController{
    private final LobbyView lobbyView;
    public LobbyController(LobbyView lobbyView) {
        this.lobbyView = lobbyView;
    }


    public void onNewPlayerConnected(VirtualTotem player) {
        Platform.runLater(() -> lobbyView.addPlayer(player));
    }

    public void onStartGame(String gameName) {
        Platform.runLater(() -> {
            System.out.println("Game started with name " + gameName);
            //gestire cambio scena
        });
    }
}

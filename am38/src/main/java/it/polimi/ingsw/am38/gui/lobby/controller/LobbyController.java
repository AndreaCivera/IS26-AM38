package it.polimi.ingsw.am38.gui.lobby.controller;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.lobby.view.LobbyView;
import javafx.application.Platform;

public class LobbyController implements IView {
    private final LobbyView lobbyView;
    public LobbyController(LobbyView lobbyView) {
        this.lobbyView = lobbyView;
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem player) {
        Platform.runLater(() -> lobbyView.addPlayer(player));
    }

    @Override
    public void onStartGame(int gameId) {
        Platform.runLater(() -> {
            System.out.println("Game started with id " + gameId);
            //gestire cambio scena
        });
    }
}

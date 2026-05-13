package it.polimi.ingsw.am38.gui.joinLobby.controller;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.joinLobby.JoinLobbyView;
import javafx.application.Platform;
/*
public class LobbyController extends GuiContext {
    private final JoinLobbyView joinLobbyView;

    public LobbyController(JoinLobbyView joinLobbyView) {
        this.joinLobbyView = joinLobbyView;
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem player) {
        Platform.runLater(() -> joinLobbyView.addPlayer(player));
    }

    @Override
    public void onStartGame(VirtualGameState virtualGameState) {
        Platform.runLater(() -> {
            System.out.println("Game started with name " + virtualGameState.getGameName());
            //gestire cambio scena
        });
    }

}
*/
package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiRouter;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer connectionToServer;

    public JoinLobbyController(GuiRouter router, IConnectionToServer connectionToServer) {
        this.router = router;
        this.connectionToServer = connectionToServer;
    }

    void onShowPlayerInLobby() {
        connectionToServer.showPlayersInLobby();
    }

    public void onPlayerReady() {
        connectionToServer.readyToPlay();
    }


}

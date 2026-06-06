package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;

public class LobbyDetailsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext context;

    public LobbyDetailsController(GuiRouter router, GuiContext context) {
        this.router = router;
        this.context = context;
        this.server = router.getConnectionToServer();
    }

    public boolean isMe(VirtualTotem vt) {
        return context.isMyTotem(vt);
    }

    public void onPlayerReady() {
        server.readyToPlay();
        server.showPlayersInLobby();
    }

    public void onJoinLobby(String name, ColorType color) {
        server.addPlayer(color, name);
        server.showPlayersInLobby();
    }

    public void onQuitLobby(){
        context.setState(GuiState.WAITING_FOR_SERVER);
        server.disconnectFromPlay();
    }

    public void onPLayersInLobby() {
        server.showPlayersInLobby();
    }

    public void handleRefresh(){server.showPlayersInLobby();}

    public GuiContext getContext() {
        return context;
    }
}
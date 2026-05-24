package it.polimi.ingsw.am38.gui.lobbydetails;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;

import java.util.Map;

public class LobbyDetailsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext context;

    public LobbyDetailsController(GuiRouter router, GuiContext context) {
        this.router = router;
        this.context = context;
        this.server = router.getConnectionToServer();
    }

    // ✅ SOURCE OF TRUTH (LOBBY)
    public ObservableValue<Map<VirtualTotem, PlayerState>> lobbyStateObservable() {
        return context.lobbyPlayersStateProperty();
    }

    // ✅ UTILITY (identificare te stesso)
    public boolean isMe(VirtualTotem vt) {
        return context.isMyTotem(vt);
    }

    // ✅ READY (server-driven)
    public void onPlayerReady() {
        Platform.runLater(server::readyToPlay);
    }

    // ✅ REFRESH PLAYERS
    public void onPlayerLobbyListRequest() {
        Platform.runLater(server::showPlayersInLobby);
    }

    // ✅ JOIN LOBBY (con enum corretto)
    public void onJoinLobby(String name, ColorType color) {
        Platform.runLater(() -> server.addPlayer(color, name));
    }

    // ✅ ACCESSO CONTEXT (per binding UI)
    public GuiContext getContext() {
        return context;
    }
}
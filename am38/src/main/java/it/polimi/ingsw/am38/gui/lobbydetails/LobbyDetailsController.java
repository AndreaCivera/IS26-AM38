package it.polimi.ingsw.am38.gui.lobbydetails;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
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

    // ✅ UTILITY
    public boolean isMe(VirtualTotem vt) {
        return context.isMyTotem(vt);
    }

    // ✅ READY → SOLO INVIO AL SERVER
    public void onPlayerReady() {
        server.readyToPlay();
    }

    // ❌ RIMUOVERE refresh manuale
    public void onPlayerLobbyListRequest() {
        // NO-OP oppure lasci solo per debug
        // server.showPlayersInLobby();
    }

    // ✅ JOIN → SOLO INVIO
    public void onJoinLobby(String name, ColorType color) {
        server.addPlayer(color, name);
    }

    // ✅ LEAVE
    public void onQuitLobby(){
        server.disconnectFromPlay();
    }

    // ✅ ACCESSO CONTEXT
    public GuiContext getContext() {
        return context;
    }
}
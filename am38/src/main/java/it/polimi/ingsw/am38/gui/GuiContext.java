package it.polimi.ingsw.am38.gui;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class GuiContext {

    private GuiRouter router;
    private final AtomicReference<GuiState> state =
            new AtomicReference<>(GuiState.MAIN_MENU);
    private Map<VirtualTotem, PlayerState> playersInLobby;
    private GuiState guiState;
    private Totem totem;

    public Map<VirtualTotem, PlayerState> getPlayersInLobby() {
        return playersInLobby;
    }

    public void setPlayersInLobby(Map<VirtualTotem, PlayerState> playersInLobby) {
        this.playersInLobby = playersInLobby;
    }

    public GuiState getState(){
        return guiState;
    }

    public void setState(GuiState guiState){
        this.guiState = guiState;
    }

    public GuiRouter getRouter() {
        return router;
    }
    public void setRouter(GuiRouter router) {
        this.router = router;
    }

    public Totem getTotem(){
        return totem;
    }

    public void setTotem(Totem totem){
        this.totem = totem;
    }

    public GuiContext() {
    }


}
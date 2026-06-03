package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

import java.util.concurrent.atomic.AtomicReference;

public class CliContext {
    private ClientSessionContext sessionContext;
    private final AtomicReference<CliState> state;

    public CliContext(CliState initialState, ClientSessionContext sessionContext) {
        this.state = new AtomicReference<>(initialState);
        this.sessionContext = sessionContext;
    }

    public CliState getState() {
        return state.get();
    }

    public void setState(CliState state) {
        this.state.set(state);
    }

    public boolean isRunning() {
        return sessionContext.isRunning();
    }

    public void stop() {
        sessionContext.stop();
    }

    public Totem getTotem() {
        return sessionContext.getTotem();
    }

    public void setTotem(Totem totem) {
        sessionContext.setTotem(totem);
    }

    public String getGameName() {
        return sessionContext.getGameName();
    }

    public void setGameName(String gameName) {
        sessionContext.setGameName(gameName);
    }

    public VirtualGameState getVirtualGameState() {
        return sessionContext.getVirtualGameState();
    }

    public void setVirtualGameState(VirtualGameState virtualGameState) {
        sessionContext.setVirtualGameState(virtualGameState);
    }

    public void refreshContext(){
        sessionContext.refreshContext();
    }
}
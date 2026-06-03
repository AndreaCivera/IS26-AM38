package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class ClientSessionContext implements ClientStateView {

    private AtomicReference<VirtualGameState> virtualGameState = new AtomicReference<>();
    private AtomicReference<Totem> totem = new AtomicReference<>();
    private AtomicReference<String> gameName = new AtomicReference<>();
    private final AtomicBoolean running = new AtomicBoolean(true);

    public Totem getTotem() {
        return totem.get();
    }

    public void setTotem(Totem totem) {
        this.totem.set(totem);
    }

    public String getGameName() {
        return gameName.get();
    }

    public void setGameName(String gameName) {
        this.gameName.set(gameName);
    }

    public VirtualGameState getVirtualGameState() {
        VirtualGameState state = virtualGameState.get();
        if (state == null) {
            throw new IllegalStateException("virtualGameState not initialized yet");
        }
        return state;
    }

    public void setVirtualGameState(VirtualGameState virtualGameState) {
        this.virtualGameState.set(virtualGameState);
    }

    public boolean isRunning() {
        return running.get();
    }

    public void stop() {
        this.running.set(false);
    }

    public void setRunning(boolean running) {
        this.running.set(running);
    }

    public void refreshContext(){
        totem = new AtomicReference<>();
        virtualGameState = new AtomicReference<>();
        gameName = new AtomicReference<>();
    }
}

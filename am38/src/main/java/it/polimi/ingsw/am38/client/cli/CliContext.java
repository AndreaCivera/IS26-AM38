package it.polimi.ingsw.am38.client.cli;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class CliContext {
    private AtomicReference<CliState> state;
    private boolean running = true;
    private AtomicReference<Totem> totem;
    private AtomicReference<List<GameParameters>> gameParameters;

    public CliContext(CliState state, boolean running) {
        if (state == null) {
            throw new NullPointerException("state is null");
        }
        this.state = new AtomicReference<>(state);
        this.state.set(state);
        this.running = running;
        this.gameParameters = new AtomicReference<>();
        this.totem = new AtomicReference<>();
    }

    public CliState getState() {
        return state.get();
    }
    public void setState(CliState state) {
        if(state == null) {
            throw  new IllegalArgumentException("State may not be null");
        }
        this.state.set(state);
    }

    public void setGameParameters(List<GameParameters> gameParameters) {
        this.gameParameters.set(gameParameters);
    }

    public List<GameParameters> getGameParameters() {
        return gameParameters.get();
    }

    public boolean isRunning() {
        return running;
    }
    public void stop() {
        running = false;
    }

    public Totem getTotem(){
        return totem.get();
    }

    public void setTotem(Totem totem){
        this.totem.set(totem);
    }
}

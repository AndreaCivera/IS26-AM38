package it.polimi.ingsw.am38.client.cli;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class CliContext {
    private CliState state = CliState.MAIN_MENU;
    private boolean running = true;
    private Totem totem;

    public CliState getState() {
        return state;
    }
    public void setState(CliState state) {
        this.state = state;
    }

    public boolean isRunning() {
        return running;
    }
    public void stop() {
        running = false;
    }

    public Totem getTotem(){ return totem;}
    public void setTotem(Totem totem){ this.totem = totem;}
}

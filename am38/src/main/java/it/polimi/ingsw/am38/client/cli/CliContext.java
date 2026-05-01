package it.polimi.ingsw.am38.client.cli;

public class CliContext {
    private CliState state = CliState.MAIN_MENU;
    private boolean running = true;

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
}

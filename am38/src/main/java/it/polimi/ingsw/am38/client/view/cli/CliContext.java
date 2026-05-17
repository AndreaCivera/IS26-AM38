package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class CliContext implements ClientStateView {
    private final ClientSessionContext sessionContext;
    private final AtomicReference<CliState> state;
    private final AtomicReference<Map<VirtualTotem, PlayerState>> playersInLobby =
            new AtomicReference<>(new HashMap<>());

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

    @Override
    public VirtualGameState getVirtualGameState() {
        return sessionContext.getVirtualGameState();
    }

    @Override
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        sessionContext.setVirtualGameState(virtualGameState);
    }

    public Map<VirtualTotem, PlayerState> getPlayersInLobby() {
        return playersInLobby.get();
    }

    public void setPlayersInLobby(Map<VirtualTotem, PlayerState> players) {
        this.playersInLobby.set(players);
    }

    public void addPlayerInLobby(VirtualTotem totem, PlayerState state) {
        Map<VirtualTotem, PlayerState> current = new HashMap<>(playersInLobby.get());
        current.put(totem, state);
        playersInLobby.set(current);
    }


    /*private AtomicReference<CliState> state;
    private AtomicReference<String> gameName;
    private AtomicBoolean running = new AtomicBoolean(true);
    private AtomicReference<Totem> totem;
    private AtomicReference<List<GameParameters>> gameParameters;
    private AtomicReference<VirtualGameState> virtualGameState;

    public CliContext(CliState state) {
        if (state == null) {
            throw new NullPointerException("state is null");
        }
        this.state = new AtomicReference<>(state);
        this.state.set(state);
        this.gameName = new AtomicReference<>();
        this.virtualGameState = new AtomicReference<>();
        this.gameParameters = new AtomicReference<>(new ArrayList<>());
        this.totem = new AtomicReference<>();
        this.gameName = new AtomicReference<>();
        this.virtualGameState = new AtomicReference<>();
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
        List<GameParameters> list = gameParameters.get();
        return list != null ? list : Collections.emptyList();
    }

    public boolean isRunning() {
        return running.get();
    }

    public void stop() {
        running.set(false);
    }

    public Totem getTotem(){
        return totem.get();
    }

    public void setTotem(Totem totem){
        this.totem.set(totem);
    }

    public void setGameName(String gameName) {
        this.gameName.set(gameName);
    }

    public String getGameName() {
        return gameName.get();
    }

    public VirtualGameState getVirtualGameState(){
        if (virtualGameState.get() == null) {
            throw new IllegalStateException("virtualGameState not initialized yet");
        }
        return virtualGameState.get();
    }

    public void setVirtualGameState(VirtualGameState virtualGameState) {
        this.virtualGameState.set(virtualGameState);
    }*/

}

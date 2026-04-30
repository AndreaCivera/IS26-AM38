package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

public class PlayerSession {
    private final Totem totem;
    private final IConnection connection;
    private PlayerState playerState;
    private volatile long lastClientMessageTime;
    private volatile long lastServerCallTime;

    public PlayerSession(Totem totem, IConnection connection) {
        this.totem = totem;
        this.connection = connection;
        this.lastClientMessageTime = System.currentTimeMillis();
        this.lastServerCallTime = System.currentTimeMillis();
        this.playerState = PlayerState.WAITING_FOR_PLAY;
    }

    public IConnection getConnection() {
        return connection;
    }

    public void markClientAlive(){
        lastClientMessageTime = System.currentTimeMillis();
    }

    public void markServerCallSuccess(){
        lastServerCallTime = System.currentTimeMillis();
    }

    public boolean isTimedOut(long currentTime, long timeout){
        return currentTime - lastClientMessageTime > timeout;
    }

    public synchronized void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    public long getLastClientMessageTime() {
        return lastClientMessageTime;
    }

    public Totem getTotem() {
        return totem;
    }
}

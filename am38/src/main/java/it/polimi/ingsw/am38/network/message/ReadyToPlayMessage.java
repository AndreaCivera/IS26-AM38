package it.polimi.ingsw.am38.network.message;

public class ReadyToPlayMessage extends ClientMessage {
    private final PlayerState playerState;
    public ReadyToPlayMessage() {
        this.playerState = PlayerState.READY_TO_PLAY;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }
}

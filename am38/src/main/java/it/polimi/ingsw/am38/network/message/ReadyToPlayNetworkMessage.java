package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class ReadyToPlayNetworkMessage extends ClientNetworkMessage {
    private final Totem totem;
    private final PlayerState playerState;
    public ReadyToPlayNetworkMessage(Totem totem,  PlayerState playerState) {
        this.playerState = playerState;
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }
}

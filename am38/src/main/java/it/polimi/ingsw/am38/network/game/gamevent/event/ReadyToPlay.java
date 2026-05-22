package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class ReadyToPlay extends GameEvent {
    private final Totem totem;

    public ReadyToPlay(Totem totem) {
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }

}

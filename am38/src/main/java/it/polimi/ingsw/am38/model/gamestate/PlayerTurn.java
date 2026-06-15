package it.polimi.ingsw.am38.model.gamestate;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class PlayerTurn {
    private final Totem totem;
    private final TurnType turnType;

    public PlayerTurn(Totem totem, TurnType turnType) {
        this.totem = totem;
        this.turnType = turnType;
    }

    public Totem getTotem() {
        return totem;
    }

    public TurnType getTurnType() {
        return turnType;
    }

    public Boolean compareTotem(Totem totem) {
        return totem.equals(this.totem);
    }
}

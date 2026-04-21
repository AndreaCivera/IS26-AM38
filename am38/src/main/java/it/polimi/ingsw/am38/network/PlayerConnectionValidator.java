package it.polimi.ingsw.am38.network;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class PlayerConnectionValidator{
    private final SessionManager sessionManager;

    public PlayerConnectionValidator(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    private boolean isValid(Totem totem) {

        if (totem == null || totem.getPlayerName() == null || totem.getColor()==null) {
            return false;
        }

        if (sessionManager.isConnected(totem)) {
            return false;
        }

        return true;
    }
}

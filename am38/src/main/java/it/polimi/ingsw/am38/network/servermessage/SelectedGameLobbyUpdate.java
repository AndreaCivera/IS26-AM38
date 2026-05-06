package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public class SelectedGameLobbyUpdate extends ServerMessage {
    private List<Totem> players;

    public SelectedGameLobbyUpdate(List<Totem> players) {
        this.players = players;
    }

    public List<Totem> getPlayers() {
        return players;
    }
}

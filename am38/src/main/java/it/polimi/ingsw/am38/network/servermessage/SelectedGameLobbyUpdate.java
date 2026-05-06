package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.List;

public class SelectedGameLobbyUpdate extends ServerMessage {
    private List<TotemDTO> players;

    public SelectedGameLobbyUpdate(List<TotemDTO> players) {
        this.players = players;
    }

    public List<TotemDTO> getPlayers() {
        return players;
    }
}

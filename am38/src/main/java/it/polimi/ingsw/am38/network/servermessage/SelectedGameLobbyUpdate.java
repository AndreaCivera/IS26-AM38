package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;

import java.util.List;

public class SelectedGameLobbyUpdate extends ServerMessage {

    private final List<PlayerInLobbyDTO> playerInLobby;

    public SelectedGameLobbyUpdate(List<PlayerInLobbyDTO> playerInLobby) {
        this.playerInLobby = playerInLobby;
    }

    public List<PlayerInLobbyDTO> getPlayerInLobby() {
        return playerInLobby;
    }
}

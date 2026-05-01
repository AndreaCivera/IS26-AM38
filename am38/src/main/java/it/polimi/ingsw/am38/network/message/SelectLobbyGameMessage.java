package it.polimi.ingsw.am38.network.message;

public class SelectLobbyGameMessage extends ClientMessage {
    private final String lobbyId;

    public SelectLobbyGameMessage(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    public String getLobbyId() {
        return lobbyId;
    }
}

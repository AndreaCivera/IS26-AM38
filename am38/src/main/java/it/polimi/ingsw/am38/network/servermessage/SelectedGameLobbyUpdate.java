package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public class SelectedGameLobbyUpdate extends ServerMessage {
    private final List<Totem> players;
    
    @JsonCreator
    public SelectedGameLobbyUpdate(
            @JsonProperty("players") List<Totem> players) {
        this.players = players;
    }

    public List<Totem> getPlayers() {
        return players;
    }
}

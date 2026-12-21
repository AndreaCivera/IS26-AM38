package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;

import java.util.List;

/**
 * Represents a server update containing the players currently present in a lobby.
 *
 * <p>This update is sent to the client when the client requests the current lobby
 * player list or when the server needs to provide lobby state information. Each
 * {@link PlayerInLobbyDTO} contains a player's totem and the corresponding player
 * state.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code playerInLobby}
 * property.</p>
 */
public class PlayerInLobbyUpdate extends ServerMessage {

    private final List<PlayerInLobbyDTO> playerInLobby;

    /**
     * Creates a new player-in-lobby update.
     *
     * @param playerInLobby the list of players currently present in the lobby
     */
    @JsonCreator
    public PlayerInLobbyUpdate(
            @JsonProperty("playerInLobby") List<PlayerInLobbyDTO> playerInLobby
    ) {
        this.playerInLobby = playerInLobby;
    }

    /**
     * Returns the players currently present in the lobby.
     *
     * @return the list of players in the lobby
     */
    public List<PlayerInLobbyDTO> getPlayerInLobby() {
        return playerInLobby;
    }
}
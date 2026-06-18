package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a client message requesting the selection of a lobby game.
 *
 * <p>This message contains the identifier of the lobby that the client wants to
 * select. The server uses this value to retrieve the corresponding lobby and
 * associate the client connection with it when possible.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code lobbyId} property.</p>
 */
public class SelectLobbyGameMessage extends ClientMessage {

    private final String lobbyId;

    /**
     * Creates a new select-lobby-game message.
     *
     * @param lobbyId the identifier of the lobby game to select
     */
    @JsonCreator
    public SelectLobbyGameMessage(
            @JsonProperty("lobbyId") String lobbyId
    ) {
        this.lobbyId = lobbyId;
    }

    /**
     * Returns the identifier of the lobby game to select.
     *
     * @return the lobby game identifier
     */
    public String getLobbyId() {
        return lobbyId;
    }
}
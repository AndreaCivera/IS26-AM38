package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a server update confirming that a player's reconnection has been accepted.
 *
 * <p>This update contains the {@link Totem} of the reconnected player and the current
 * {@link GameStateDTO}. The client uses this information to restore its local game
 * state after reconnection.</p>
 *
 * <p>The constructor and getters are annotated with Jackson properties so that the
 * update can be serialized and deserialized using the {@code totem} and
 * {@code gameStateDTO} JSON properties.</p>
 */
public class ReconnectionAcceptedUpdate extends ServerMessage {

    private final Totem totem;
    private final GameStateDTO gameStateDTO;

    /**
     * Creates a new reconnection-accepted update.
     *
     * @param totem the totem of the reconnected player
     * @param gameStateDTO the current game state to send to the reconnected player
     */
    @JsonCreator
    public ReconnectionAcceptedUpdate(
            @JsonProperty("totem") Totem totem,
            @JsonProperty("gameStateDTO") GameStateDTO gameStateDTO
    ) {
        this.totem = totem;
        this.gameStateDTO = gameStateDTO;
    }

    /**
     * Returns the totem of the reconnected player.
     *
     * @return the reconnected player's totem
     */
    @JsonProperty("totem")
    public Totem getTotem() {
        return totem;
    }

    /**
     * Returns the current game state sent after reconnection.
     *
     * @return the current game state DTO
     */
    @JsonProperty("gameStateDTO")
    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}
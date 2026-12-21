package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

/**
 * Represents a server update notifying clients that an event card has been applied.
 *
 * <p>This update contains the event card that produced the effects and the list of
 * effects applied to the affected players. Each effect describes the updated point
 * values for a specific player.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code event} and
 * {@code effectOnPlayers} properties.</p>
 */
public class EventEffectUpdate extends ServerMessage {

    private final CardDTO event;
    private final List<EventEffect> effectOnPlayers;

    /**
     * Creates a new event-effect update.
     *
     * @param event the DTO representing the applied event card
     * @param effectOnPlayers the list of effects applied to the players
     */
    @JsonCreator
    public EventEffectUpdate(
            @JsonProperty("event") CardDTO event,
            @JsonProperty("effectOnPlayers") List<EventEffect> effectOnPlayers
    ) {
        this.event = event;
        this.effectOnPlayers = effectOnPlayers;
    }

    /**
     * Returns the event card that produced the effects.
     *
     * @return the applied event card DTO
     */
    public CardDTO getEvent() {
        return event;
    }

    /**
     * Returns the effects applied to the players.
     *
     * @return the list of event effects
     */
    public List<EventEffect> getEffectOnPlayers() {
        return effectOnPlayers;
    }
}
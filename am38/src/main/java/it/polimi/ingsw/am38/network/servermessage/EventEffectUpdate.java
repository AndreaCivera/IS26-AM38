package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

public class EventEffectUpdate extends ServerMessage {

    private final CardDTO event;
    private final List<EventEffect> effectOnPlayers;

    @JsonCreator
    public EventEffectUpdate(
            @JsonProperty("event") CardDTO event,
            @JsonProperty("effectOnPlayers") List<EventEffect> effectOnPlayers
    ) {
        this.event = event;
        this.effectOnPlayers = effectOnPlayers;
    }

    public CardDTO getEvent() {
        return event;
    }

    public List<EventEffect> getEffectOnPlayers() {
        return effectOnPlayers;
    }
}

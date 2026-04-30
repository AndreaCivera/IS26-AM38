
package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(
                value = AddPlayer.class,
                name = "ADD_PLAYER"
        ),
        @JsonSubTypes.Type(
                value = ChooseCard.class,
                name = "CHOOSE_CARD"
        ),
        @JsonSubTypes.Type(
                value = ReadyToPlay.class,
                name = "READY_TO_PLAY"
        ),
        @JsonSubTypes.Type(
                value = SetPosition.class,
                name = "SET_POSITION"
        ),
        @JsonSubTypes.Type(
                value = PlayerDisconnected.class,
                name = "PLAYER_DISCONNECTED"
        )
})
public abstract class GameEvent {
}

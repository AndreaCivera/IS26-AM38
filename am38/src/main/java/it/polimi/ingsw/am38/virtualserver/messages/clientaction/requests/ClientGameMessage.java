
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
                value = AddPlayerRequest.class,
                name = "ADD_PLAYER"
        ),
        @JsonSubTypes.Type(
                value = ChooseCardRequest.class,
                name = "CHOOSE_CARD"
        ),
        @JsonSubTypes.Type(
                value = ReadyToPlayRequest.class,
                name = "READY_TO_PLAY"
        ),
        @JsonSubTypes.Type(
                value = SetPositionRequest.class,
                name = "SET_POSITION"
        )
})
public abstract class ClientGameMessage {
}

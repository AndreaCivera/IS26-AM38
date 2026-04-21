package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.*;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)

@JsonSubTypes({
        @JsonSubTypes.Type(
                value = ClientGameNetworkMessage.class,
                name = "CLIENT_NETWORK_GAME"
        ),
        @JsonSubTypes.Type(
                value = AddPlayerNetworkMessage.class,
                name = "ADD_PLAYER"
        ),
        @JsonSubTypes.Type(
                value = ReadyToPlayNetworkMessage.class,
                name = "READY_TO_PLAY"
        ),
})
public abstract class C55lientNetworkMessage {
}

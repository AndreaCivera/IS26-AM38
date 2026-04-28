
package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.am38.board.playerHand.Totem;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)

@JsonSubTypes({
        @JsonSubTypes.Type(value = NewPlayerConnectedUpdate.class, name = "NEW_PLAYER_CONNECTED"),
        @JsonSubTypes.Type(value = NewPlayerStateUpdate.class, name = "NEW_PLAYER_STATE"),
        @JsonSubTypes.Type(value = RoundEndedUpdate.class, name = "ROUND_ENDED"),
        @JsonSubTypes.Type(value = EndGameScoringUpdate.class, name = "END_GAME_SCORING"),
        @JsonSubTypes.Type(value = StartGameUpdate.class, name = "ALL_GAME_UPDATE"),
        @JsonSubTypes.Type(value = SetPositionUpdate.class, name = "SET_POSITION"),
        @JsonSubTypes.Type(value = ChooseCardUpdate.class, name = "CHOOSE_CARD"),
        @JsonSubTypes.Type(value = ErrorMessage.class, name = "ERROR"),
        @JsonSubTypes.Type(value = AcceptedConnectionUpdate.class, name = "ACCEPTED_CONNECTION"),
})

public abstract class ServerMessage {

    protected ServerMessage() {
        // necessario per Jackson
    }
}

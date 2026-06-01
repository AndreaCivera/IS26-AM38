package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DBScoringMessage extends ClientMessage {
    private final Integer numOfPlayer;

    @JsonCreator
    public DBScoringMessage(
            @JsonProperty("numOfPlayer") Integer numOfPlayer
        ) {
        this.numOfPlayer = numOfPlayer;
    }

    public Integer getNumOfPlayer(){
        return numOfPlayer;
    }

}

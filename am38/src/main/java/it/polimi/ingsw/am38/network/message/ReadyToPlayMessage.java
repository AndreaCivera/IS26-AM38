package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;

public class ReadyToPlayMessage extends ClientMessage {

    @JsonCreator
    public ReadyToPlayMessage() {
    }
}
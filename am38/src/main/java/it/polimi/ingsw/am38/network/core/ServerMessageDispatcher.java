
package it.polimi.ingsw.am38.network.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.virtualserver.IConnectionHandler;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.ClientActionApplier;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

public class ServerMessageDispatcher {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static ClientMessage dispatch(String action) throws InvalidFormatActionException {
        try {
            ClientMessage message = mapper.readValue(action, ClientMessage.class);
            return message;
        } catch (JsonProcessingException e) {
            throw new InvalidFormatActionException();
        }
    }
}

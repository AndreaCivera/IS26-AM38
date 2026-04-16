
package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.virtualserver.IConnectionHandler;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

public class ClientActionMapper {
    private final ObjectMapper mapper;
    private final ClientActionApplier clientActionApplier;

    public ClientActionMapper(IControllerToTurnMachine controllerToTurnMachine, IConnectionHandler connectionHandler) {
        this.mapper = new ObjectMapper();
        this.clientActionApplier = new ClientActionApplier(controllerToTurnMachine, connectionHandler);
    }

    public void getAction(String action) throws InvalidFormatActionException {
        try {
            ClientMessage message =
                    mapper.readValue(action, ClientMessage.class);

            clientActionApplier.handle(message);

        } catch (JsonProcessingException e) {
            throw new InvalidFormatActionException();
        }
    }
}

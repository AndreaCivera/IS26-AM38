
package it.polimi.ingsw.am38.network.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

public class ClientMessageHandler {
    private final ObjectMapper mapper;
    private final MessageQueue queue = new MessageQueue();

    public ClientMessageHandler() {
        this.mapper = new ObjectMapper();
    }

    public void handle(String action) throws InvalidFormatActionException {
        try {
            ClientGameMessage message = mapper.readValue(action, ClientGameMessage.class);
            queue.enqueue(message);
        } catch (JsonProcessingException e) {
            throw new InvalidFormatActionException();
        }
    }
}

package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.network.message.ClientNetworkMessage;
import it.polimi.ingsw.am38.network.update.ClientCallback;

public interface ClientToServer {
    void sendAction(ClientNetworkMessage message, ClientCallback callback) throws InvalidFormatActionException;
}

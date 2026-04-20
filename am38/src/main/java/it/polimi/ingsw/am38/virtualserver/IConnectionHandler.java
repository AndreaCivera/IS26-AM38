package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.AddPlayerRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ReadyToPlayRequest;

public interface IConnectionHandler {
    void handle(ReadyToPlayRequest readyToPlayRequest);
    void handle(AddPlayerRequest addPlayerRequest);
}

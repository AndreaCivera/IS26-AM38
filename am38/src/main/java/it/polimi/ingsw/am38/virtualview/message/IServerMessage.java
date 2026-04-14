package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.turnmachine.IVirtualView;

public interface IServerMessage {
    void execute(IVirtualView virtualView);
}

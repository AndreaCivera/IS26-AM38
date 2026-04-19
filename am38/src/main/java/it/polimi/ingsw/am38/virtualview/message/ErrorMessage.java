package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.network.api.IVirtualView;

public class ErrorMessage implements IServerMessage {
    private String reason;

    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}

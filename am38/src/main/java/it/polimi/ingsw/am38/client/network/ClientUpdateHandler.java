package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.client.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.NewPlayerConnectedUpdate;

import java.util.HashMap;
import java.util.Map;

public class ClientUpdateHandler implements Runnable{
    private final MessageServerQueue serverQueue;
    private final IView view;
    private final Map<Class<?>, handleUpdateMessageMethod> messageMethodMap;

    Boolean running = true;

    public ClientUpdateHandler(MessageServerQueue serverQueue, IView view, RMIConnectionHandler){
        this.view = view;
        this.serverQueue = serverQueue;
        this.messageMethodMap = new HashMap<>();

        messageMethodMap.put(NewPlayerConnectedUpdate.class, (handleUpdateMessageMethod<NewPlayerConnectedUpdate>) this::handle));
    }

    @Override
    public void run() {
        while(true){

        }
    }

    private void handle(NewPlayerConnectedUpdate newPlayerConnectedUpdate){
        VirtualTotem totem = DTOVirtualMapper.convertTo(newPlayerConnectedUpdate.getNewPlayer());
        view.onNewPlayerConnected(totem);
    }

}

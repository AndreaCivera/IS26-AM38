package it.polimi.ingsw.am38.client.network;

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

        messageMethodMap.add()
    }

    @Override
    public void run() {
        while(true){

        }
    }
}

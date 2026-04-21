package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.request.ClientMessageHandler;
import it.polimi.ingsw.am38.network.request.IMessageReceiver;
import it.polimi.ingsw.am38.network.update.ClientCallback;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.io.PrintWriter;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class RmiClientHandler extends UnicastRemoteObject implements ClientToServer {

    private final SessionManager sessionManager;
    private final ClientMessageHandler handler;

    protected RmiClientHandler(SessionManager sessionManager, ClientMessageHandler handler) throws Exception {
        this.sessionManager = sessionManager;
        this.handler = handler;
    }

    @Override
    public void sendAction(ClientNetworkMessage clientNetworkMessage, ClientCallback callback){
        try {
            if(clientNetworkMessage instanceof ClientGameNetworkMessage){
                handler.handle(((ClientGameNetworkMessage) clientNetworkMessage).getJsonGameMessage());
            }
            if(clientNetworkMessage instanceof AddPlayerNetworkMessage){
                ColorType colorType = ((AddPlayerNetworkMessage) clientNetworkMessage).getColor();
                String playerName = ((AddPlayerNetworkMessage) clientNetworkMessage).getPlayerName();
                if (!sessionManager.isAlreadyChosen(colorType, playerName)) {
                    sessionManager.addPlayer(new Totem(playerName, colorType), new RMIConnection(callback));
                }
                else{
                    //TODO
                    throw new Exception("Player is already chosen");
                }
            }
            if (clientNetworkMessage instanceof ReadyToPlayNetworkMessage){
                Totem totem = ((ReadyToPlayNetworkMessage) clientNetworkMessage).getTotem();
                if (sessionManager.isConnected(totem)){
                    sessionManager.setState(totem, PlayerState.READY_TO_PLAY);
                }
                else {
                    //TODO
                    throw new Exception("Player is not connected");
                }
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
}

package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnectionHandler implements IConnectionToServer {
    private final ClientToServer server;
    private final Callback clientCallback;

    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) throws RemoteException {
        this.server = server;
        this.clientCallback = clientCallback;
    }

    @Override
    public void addPlayer(ColorType color, String playerName) throws ConnectionException, RemoteException {
        server.addPlayer(color, playerName);
    }

    private void handleError(Exception e) {
        System.err.println("Errore RMI");
        e.printStackTrace();
    }


    @Override
    public void showGames() throws RemoteException {
        clientCallback.onSendGameParameters(server.getGames());
    }

    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException, RemoteException {
        server.selectLobbyGame(gameName, clientCallback);
    }

    @Override
    public void readyToPlay() throws ConnectionException, RemoteException {
        server.readyToPlay();
    }

    @Override
    public void setPosition(Integer position) throws RemoteException {
        server.setPosition(position);
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException {
        server.chooseCard(selectedCharacters, selectedBuilding);
    }

    @Override
    public void ping() throws PingException {
        try {
            server.ping();
        } catch (Exception e) {
            throw new PingException("Connessione RMI: ping error");
        }
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters) throws ConnectionException, RemoteException {
        server.addNewGameLobby(gameParameters);
    }

    @Override
    public void reconnect(Totem totem, String gameId) throws ConnectionException, RemoteException {
        server.reconnect(totem, gameId);
    }

    @Override
    public void showPlayersInLobby() throws ConnectionException, RemoteException {
        server.showPlayerInLobby();
    }
}

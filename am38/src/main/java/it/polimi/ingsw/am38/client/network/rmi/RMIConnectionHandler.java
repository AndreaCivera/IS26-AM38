package it.polimi.ingsw.am38.client.network.rmi;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnectionHandler implements IConnectionToServer {

    private final ClientToServer server;
    private final Callback clientCallback;
    private volatile boolean connected = true;

    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) {
        this.server = server;
        this.clientCallback = clientCallback;
    }

    @FunctionalInterface
    private interface RemoteCall<T> {
        T call() throws RemoteException, ConnectionException;
    }

    private <T> T safeCall(RemoteCall<T> action) throws RemoteException, ConnectionException {
        if (!connected) {
            throw new RemoteException("RMI connection already closed");
        }
        try {
            return action.call();
        } catch (ConnectionException | RemoteException e) {
            handleDisconnection(e);
            throw e;
        }
    }

    private void safeRun(RemoteCall<Void> action) throws RemoteException, ConnectionException {
        safeCall(action);
    }

    private void handleDisconnection(Exception e) {
        if (!connected) return;
        connected = false;
        try {
            clientCallback.onRmiConnectionError();
        } catch (RemoteException _) {
        }
        System.err.println("RMI Connection lost!");
    }

    private void handleException(Exception e) {
        if (e instanceof RemoteException) {
            handleDisconnection(e);
        } else if (e instanceof ConnectionException) {
            try {
                clientCallback.onError((ConnectionException) e);
            } catch (RemoteException ex) {
                handleDisconnection(ex);
            }
        }
    }

    @Override
    public void addPlayer(ColorType color, String playerName) {
        try {
            safeRun(() -> {
                server.addPlayer(color, playerName);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void showGames() {
        try {
            List<GameParameters> games = safeCall(server::getGames);
            clientCallback.onSendGameParameters(games);
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void selectLobbyGame(String gameName) {
        try {
            safeRun(() -> {
                server.selectLobbyGame(gameName, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void readyToPlay() {
        try {
            safeRun(() -> {
                server.readyToPlay();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void setPosition(Integer position) {
        try {
            safeRun(() -> {
                server.setPosition(position);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters,
                           List<CardDTO> selectedBuilding) {
        try {
            safeRun(() -> {
                server.chooseCard(selectedCharacters, selectedBuilding);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void ping() throws PingException {
        if (!connected) {
            throw new PingException("Connection already closed");
        }
        try {
            server.ping();
        } catch (RemoteException e) {
            handleDisconnection(e);
            throw new PingException("RMI connection lost");
        }
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters) {
        try {
            safeRun(() -> {
                server.addNewGameLobby(gameParameters);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void reconnect(Totem totem, String gameId) {
        try {
            safeRun(() -> {
                server.reconnect(totem, gameId, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void showPlayersInLobby() {
        try {
            safeRun(() -> {
                server.showPlayerInLobby();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void disconnectFromPlay(){
        try {
            safeRun(() -> {
                server.quitFromGame();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    @Override
    public void showLeaderBoard(Integer numOfPlayer){
        try {
            safeRun(() -> {
                server.handleDBScoring(numOfPlayer, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }
}
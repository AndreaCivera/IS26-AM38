package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.game.gamevent.event.*;

import it.polimi.ingsw.am38.DTO.CardDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class RmiClientHandler extends UnicastRemoteObject implements ClientToServer {

    private LobbyGame lobbyGame;
    private Totem totem;
    private Callback callback;

    protected RmiClientHandler() throws Exception {
        super();
        this.lobbyGame = null;
        this.totem = null;
        this.callback = null;
    }

    // =========================
    // INFO LOBBY
    // =========================

    @Override
    public List<GameParameters> getGames() throws RemoteException {
        return LobbyGameManager.getAllGamesAsList();
    }

    // =========================
    // BOOTSTRAP LOBBY (diretto OK)
    // =========================

    @Override
    public void selectLobbyGame(String gameName, Callback callback) throws ConnectionException {
        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }

        this.callback = callback;

        LobbyGame lobby = LobbyGameManager.getGameById(gameName);

        // bootstrap → unico caso diretto
        lobby.addGameEvent(new ConnectRmiPlayer(this));
    }

    // =========================
    // HANDLER → EVENTI
    // =========================

    @Override
    public void addPlayer(ColorType color, String name, Callback callback) throws ConnectionException {
        checkLobby();
        ensureNotConnected();

        this.callback = callback;

        lobbyGame.addGameEvent(
                new AddRmiPlayer(
                        name,
                        this,
                        color,
                        callback
                )
        );
    }

    @Override
    public void readyToPlay() throws ConnectionException {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ReadyToPlay(totem)
        );
    }

    @Override
    public void setPosition(Integer position) throws RemoteException {
        checkPlayerSilently();

        if (lobbyGame != null && totem != null) {
            lobbyGame.addGameEvent(
                    new SetPosition(totem, position)
            );
        }
    }

    @Override
    public void chooseCard(List<CardDTO> characterCards,
                           List<CardDTO> buildingCards) throws RemoteException {

        checkPlayerSilently();

        if (lobbyGame != null && totem != null) {
            lobbyGame.addGameEvent(
                    new ChooseCard(totem, characterCards, buildingCards)
            );
        }
    }

    @Override
    public void ping() {
        if (lobbyGame != null && totem != null) {
            lobbyGame.addGameEvent(
                    new PingEvent(totem)
            );
        }
    }

    // =========================
    // VALIDATION
    // =========================

    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    private void checkPlayer() {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    // versione senza eccezione (utile per ping e remote soft)
    private void checkPlayerSilently() {
        if (totem == null || lobbyGame == null) {
            System.out.println("[RMI] Player not ready");
        }
    }

    private void ensureNotConnected() {
        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }
    }

    // =========================
    // CALLBACK DAL COORDINATOR
    // =========================

    public synchronized void acceptConnection(Totem totem, Callback callback) {
        this.totem = totem;
        this.callback = callback;
    }

    public synchronized void acceptLobby(LobbyGame lobbyGame) {
        this.lobbyGame = lobbyGame;
    }

    // =========================
    // GETTER
    // =========================

    public Callback getCallback() {
        return callback;
    }
}

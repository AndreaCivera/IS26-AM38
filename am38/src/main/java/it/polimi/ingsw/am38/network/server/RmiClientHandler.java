package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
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
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RmiClientHandler implements ClientToServer {

    private LobbyGame lobbyGame;
    private Totem totem;
    private Callback callback;
    private final Object lock = new Object();

    protected RmiClientHandler() {
        super();
        this.lobbyGame = null;
        this.totem = null;
        this.callback = null;
    }

    @Override
    public List<GameParameters> getGames() throws RemoteException {
        return LobbyGameManager.getAllGamesAsList();
    }

    @Override
    public void selectLobbyGame(String gameName, Callback callback) throws ConnectionException, RemoteException {
        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }

        this.callback = callback;


        try{
            LobbyGame lobby = LobbyGameManager.getGameById(gameName);
            lobby.addGameEvent(new ConnectRmiPlayer(this));
        } catch (ConnectionException e) {
            callback.onError(new ConnectionException(
                    "Game not found",
                    ConnectionErrorType.GAME_LOBBY_NOT_FOUND
            ));
        }
    }

    @Override
    public void addPlayer(ColorType color, String name) throws ConnectionException {
        checkLobby();
        ensureNotConnected();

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
        Totem t;
        LobbyGame g;

        synchronized (lock) {
            if (!isPlayerReady())
                throw new ConnectionException("Totem o lobbygame null", ConnectionErrorType.PLAYER_NOT_IN_GAME);

            t = totem;
            g = lobbyGame;
        }

        g.addGameEvent(new ReadyToPlay(t));
    }

    @Override
    public void setPosition(Integer position) throws RemoteException {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(
                    new SetPosition(totem, position)
            );
        }
    }

    @Override
    public void chooseCard(List<CardDTO> characterCards,
                           List<CardDTO> buildingCards) throws RemoteException {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(
                    new ChooseCard(totem, characterCards, buildingCards)
            );
        }
    }

    @Override
    public void ping() {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(
                    new PingEvent(totem)
            );
        }
    }

    @Override
    public void addNewGameLobby(GameParameters game) throws RemoteException {
        LobbyGameManager.addNewGameLobby(game);
    }

    @Override
    public void showPlayerInLobby() throws ConnectionException, RemoteException {
        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();
        callback.onSelectedLobby(players);
    }

    @Override
    public void reconnect(Totem totem, String gameId) throws ConnectionException, RemoteException {
        LobbyGame lobby = LobbyGameManager.getGameById(gameId);
        lobby.onPlayerReconnected(totem);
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
        synchronized (lock) {
            if (!isPlayerReady()) {
                throw new ConnectionException(
                        "Player not ready",
                        ConnectionErrorType.PLAYER_NOT_IN_GAME
                );
            }
        }
    }

    private boolean isPlayerReady() {
        synchronized (lock) {
            return totem != null && lobbyGame != null;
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

    public synchronized void acceptConnection(Totem totem, Callback callback) {
        this.totem = totem;
        this.callback = callback;
    }

    public synchronized void acceptLobby(LobbyGame lobbyGame) throws RemoteException {
        this.lobbyGame = lobbyGame;

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        callback.onSelectedLobby(players);
    }

    // =========================
    // GETTER
    // =========================

    public Callback getCallback() {
        synchronized (lock) {
            return callback;
        }
    }
}

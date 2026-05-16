package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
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
import java.util.List;

public class RmiClientHandler implements ClientToServer {

    private LobbyGame lobbyGame;
    private Totem totem;
    private Callback callback;

    private final Object lock = new Object();

    protected RmiClientHandler() {
        this.lobbyGame = null;
        this.totem = null;
        this.callback = null;
    }

    // =========================
    // SAFE CALLBACK UTILS
    // =========================

    @FunctionalInterface
    private interface CallbackCall {
        void call() throws RemoteException;
    }

    private void safeCallback(CallbackCall action) {
        try {
            action.call();
        } catch (RemoteException e) {
            handleDisconnection(e);
        }
    }

    private void handleDisconnection(Exception e) {
        System.err.println("⚠ Client disconnesso (RMI)");
        e.printStackTrace();
        synchronized (lock) {
            if (lobbyGame != null && totem != null) {
                lobbyGame.addGameEvent(new PlayerDisconnected(totem));
            }
        }
    }

    // =========================
    // METHODS
    // =========================

    @Override
    public List<GameParameters> getGames() {
        return LobbyGameManager.getAllGamesAsList();
    }

    @Override
    public void selectLobbyGame(String gameName, Callback callback)
            throws ConnectionException {

        synchronized (lock) {
            if (totem != null) {
                throw new ConnectionException(
                        "Already connected",
                        ConnectionErrorType.PLAYER_ALREADY_CONNECTED
                );
            }
            this.callback = callback;
        }

        try {
            LobbyGame lobby = LobbyGameManager.getGameById(gameName);
            lobby.addGameEvent(new ConnectRmiPlayer(this));
        } catch (ConnectionException e) {

            safeCallback(() ->
                    callback.onError(new ConnectionException(
                            "Game not found",
                            ConnectionErrorType.GAME_LOBBY_NOT_FOUND
                    ))
            );
        }
    }

    @Override
    public void addPlayer(ColorType color, String name)
            throws ConnectionException {

        checkLobby();
        ensureNotConnected();

        lobbyGame.addGameEvent(
                new AddRmiPlayer(name, this, color, callback)
        );
    }

    @Override
    public void readyToPlay() throws ConnectionException {
        Totem t;
        LobbyGame g;

        synchronized (lock) {
            if (!isPlayerReady()) {
                throw new ConnectionException(
                        "Player not ready",
                        ConnectionErrorType.PLAYER_NOT_IN_GAME
                );
            }
            t = totem;
            g = lobbyGame;
        }

        g.addGameEvent(new ReadyToPlay(t));
    }

    @Override
    public void setPosition(Integer position) {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(new SetPosition(totem, position));
        }
    }

    @Override
    public void chooseCard(List<CardDTO> characterCards,
                           List<CardDTO> buildingCards) {

        if (isPlayerReady()) {
            lobbyGame.addGameEvent(
                    new ChooseCard(totem, characterCards, buildingCards)
            );
        }
    }

    @Override
    public void ping() {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(new PingEvent(totem));
        }
    }

    @Override
    public void addNewGameLobby(GameParameters game) {
        LobbyGameManager.addNewGameLobby(game);
    }

    @Override
    public void showPlayerInLobby()
            throws ConnectionException {

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        safeCallback(() ->
                callback.onSelectedLobby(players)
        );
    }

    @Override
    public void reconnect(Totem totem, String gameId)
            throws ConnectionException {

        LobbyGame lobby = LobbyGameManager.getGameById(gameId);

        synchronized (lock) {
            this.totem = totem;
            this.lobbyGame = lobby;
        }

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

    // =========================
    // SERVER HOOKS
    // =========================

    public void acceptConnection(Totem totem, Callback callback) {
        synchronized (lock) {
            this.totem = totem;
            this.callback = callback;
        }
    }

    public void acceptLobby(LobbyGame lobbyGame) {
        synchronized (lock) {
            this.lobbyGame = lobbyGame;
        }

        safeCallback(() ->
                callback.onSelectedLobby(lobbyGame.getPlayers())
        );
    }

    public Callback getCallback() {
        synchronized (lock) {
            return callback;
        }
    }
}
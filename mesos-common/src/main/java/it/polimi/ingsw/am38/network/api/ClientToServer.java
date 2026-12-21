package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;


import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Remote interface used by clients to send commands and requests to the server.
 * <p>
 * Implementations handle lobby management, player registration, game actions,
 * reconnection, ping requests, and leaderboard retrieval through RMI.
 * </p>
 */
public interface ClientToServer extends Remote {

    /**
     * Returns the list of available games.
     *
     * @return the available game parameters
     * @throws RemoteException if the remote call fails
     */
    List<GameParameters> getGames() throws RemoteException;

    /**
     * Selects a game lobby for the client.
     *
     * @param gameName the name of the game lobby to select
     * @param callback the callback used to notify the client
     * @throws RemoteException if the remote call fails
     */
    void selectLobbyGame(String gameName, Callback callback) throws RemoteException;

    /**
     * Adds a player to the selected lobby.
     *
     * @param color the color chosen by the player
     * @param name the name chosen by the player
     * @throws RemoteException if the remote call fails
     */
    void addPlayer(ColorType color, String name) throws RemoteException;

    /**
     * Marks the player as ready to start playing.
     *
     * @throws RemoteException if the remote call fails
     * @throws ConnectionException if the player cannot be marked as ready
     */
    void readyToPlay() throws RemoteException, ConnectionException;

    /**
     * Sends the selected bidding position to the server.
     *
     * @param position the selected bidding position
     * @throws RemoteException if the remote call fails
     */
    void setPosition(Integer position) throws RemoteException;

    /**
     * Sends the selected cards to the server.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuilding the selected building cards
     * @throws RemoteException if the remote call fails
     */
    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException;

    /**
     * Sends a ping request to the server.
     *
     * @throws RemoteException if the remote call fails
     */
    void ping() throws RemoteException;

    /**
     * Creates a new game lobby.
     *
     * @param game the parameters of the game lobby to create
     * @throws RemoteException if the remote call fails
     */
    void addNewGameLobby(GameParameters game) throws RemoteException;

    /**
     * Requests the list of players in the selected lobby.
     *
     * @throws ConnectionException if the lobby players cannot be retrieved
     * @throws RemoteException if the remote call fails
     */
    void showPlayerInLobby() throws ConnectionException, RemoteException;

    /**
     * Reconnects a player to an existing game.
     *
     * @param totem the totem of the reconnecting player
     * @param gameId the identifier of the game to reconnect to
     * @param callback the callback used to notify the client
     * @throws ConnectionException if the reconnection fails
     * @throws RemoteException if the remote call fails
     */
    void reconnect(Totem totem, String gameId, Callback callback) throws ConnectionException, RemoteException;

    /**
     * Quits the current game.
     *
     * @throws ConnectionException if the game cannot be quit
     * @throws RemoteException if the remote call fails
     */
    void quitFromGame() throws ConnectionException,RemoteException;

    /**
     * Requests leaderboard results from the database.
     *
     * @param numOfPlayer the number of players used to filter the leaderboard
     * @param callback the callback used to return the leaderboard results
     * @throws ConnectionException if the leaderboard cannot be retrieved
     * @throws RemoteException if the remote call fails
     */
    void handleDBScoring(Integer numOfPlayer, Callback callback) throws ConnectionException, RemoteException;
}
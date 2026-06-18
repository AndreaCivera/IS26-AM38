package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Remote callback interface used by the server to notify clients about game,
 * lobby, connection, and error events.
 * <p>
 * Implementations receive asynchronous updates from the server through RMI.
 * </p>
 */
public interface Callback extends Remote {

    /**
     * Notifies the client that a lobby has been selected.
     *
     * @param playerInLobby the players currently present in the selected lobby
     * @throws RemoteException if the remote callback fails
     */
    void onSelectedLobby(List<PlayerInLobbyDTO> playerInLobby) throws RemoteException;

    /**
     * Notifies the client that the game has started.
     *
     * @param gameStateDTO the initial game state
     * @throws RemoteException if the remote callback fails
     */
    void onStartGame(GameStateDTO gameStateDTO) throws RemoteException;

    /**
     * Notifies the client that a player has selected a position.
     *
     * @param totemDTO the totem of the player who selected the position
     * @param position the selected position
     * @throws RemoteException if the remote callback fails
     */
    void onSetPosition(TotemDTO totemDTO, Integer position) throws RemoteException;

    /**
     * Notifies the client that the round has ended.
     *
     * @param gameStateDTO the game state at the end of the round
     * @param roundNumber the number of the ended round
     * @throws RemoteException if the remote callback fails
     */
    void onRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) throws RemoteException;

    /**
     * Notifies the client that the game has ended.
     *
     * @param scoringResultsDTO the final scoring results
     * @throws RemoteException if the remote callback fails
     */
    void onEndGame(ScoringResultsDTO scoringResultsDTO) throws RemoteException;

    /**
     * Notifies the client that a player has chosen cards.
     *
     * @param totemDTO the totem of the player who chose the cards
     * @param cardDTOList the selected cards
     * @param newFoodPoint the player's updated food points
     * @param newPrestigePoint the player's updated prestige points
     * @throws RemoteException if the remote callback fails
     */
    void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoint, Integer newPrestigePoint) throws RemoteException;

    /**
     * Notifies the client that a new player has joined.
     *
     * @param totemDTO the totem of the new player
     * @throws RemoteException if the remote callback fails
     */
    void onAddNewPlayer(TotemDTO totemDTO) throws RemoteException;

    /**
     * Notifies the client that a player's state has changed.
     *
     * @param totemDTO the totem of the player whose state changed
     * @param playerState the new player state
     * @throws RemoteException if the remote callback fails
     */
    void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState)throws RemoteException;

    /**
     * Notifies the client that a pong response has been received.
     *
     * @throws RemoteException if the remote callback fails
     */
    void onPong() throws RemoteException;

    /**
     * Notifies the client that an event card has been applied.
     *
     * @param eventApplied the effects produced by the event
     * @param event the event card that was applied
     * @throws RemoteException if the remote callback fails
     */
    void updateEventApplied(List<EventEffect> eventApplied, CardDTO event) throws RemoteException;

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the totem of the reconnected player
     * @throws RemoteException if the remote callback fails
     */
    void updatePlayerReconnected(TotemDTO totemDTO) throws RemoteException;

    /**
     * Notifies the client that a player has disconnected.
     *
     * @param totemDTO the totem of the disconnected player
     * @param gamePhase the game phase in which the disconnection occurred
     * @throws RemoteException if the remote callback fails
     */
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) throws RemoteException;

    /**
     * Notifies the client that it must wait for reconnection handling.
     *
     * @throws RemoteException if the remote callback fails
     */
    void onReconnectionWaiting() throws RemoteException;

    /**
     * Sends available game parameters to the client.
     *
     * @param gameParameters the available game parameters
     * @throws RemoteException if the remote callback fails
     */
    void onSendGameParameters(List<GameParameters> gameParameters) throws  RemoteException;

    /**
     * Notifies the client that its connection has been accepted.
     *
     * @param totem the totem assigned to the accepted connection
     * @throws RemoteException if the remote callback fails
     */
    void updateAcceptedConnection(Totem totem) throws RemoteException;

    /**
     * Sends the scoring leaderboard stored in the database.
     *
     * @param leaderBoard the stored game results
     * @throws RemoteException if the remote callback fails
     */
    void onScoringDatabase(List<GameResultEntry> leaderBoard) throws RemoteException;

    /**
     * Notifies the client about a game error.
     *
     * @param error the game exception to report
     * @throws RemoteException if the remote callback fails
     */
    void onError(GameException error)throws RemoteException;

    /**
     * Notifies the client about a connection error.
     *
     * @param error the connection exception to report
     * @throws RemoteException if the remote callback fails
     */
    void onError(ConnectionException error) throws RemoteException;

    /**
     * Notifies the client that the game has been quit.
     *
     * @throws RemoteException if the remote callback fails
     */
    void onQuitGame() throws RemoteException;

    /**
     * Notifies the client that a player has been activated again.
     *
     * @param totem the totem of the activated player
     * @param gameStateDTO the current game state sent to the activated player
     * @throws RemoteException if the remote callback fails
     */
    void onPlayerActivated(Totem totem, GameStateDTO gameStateDTO) throws RemoteException;

    /**
     * Notifies the client about an RMI connection error.
     *
     * @throws RemoteException if the remote callback fails
     */
    void onRmiConnectionError() throws RemoteException;

    /**
     * Sends the updated player-turn order to the client.
     *
     * @param playerTurns the updated player turns
     * @throws RemoteException if the remote callback fails
     */
    void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) throws RemoteException;
}
package it.polimi.ingsw.am38.client.network.api;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.ping.PingAction;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

/**
 * Defines the operations used by the client to communicate with the server.
 *
 * <p>This interface represents the client-side abstraction of a connection to the
 * server. Implementations may use different transport mechanisms, such as TCP sockets
 * or RMI, while exposing the same operations to the rest of the client application.</p>
 *
 * <p>The interface includes lobby management operations, player actions, reconnection
 * support, disconnection handling, leaderboard requests and ping support inherited
 * from {@link PingAction}.</p>
 */
public interface IConnectionToServer extends PingAction {

    /**
     * Requests the list of available game lobbies from the server.
     */
    void showGames();

    /**
     * Selects the lobby game identified by the specified name.
     *
     * @param gameName the name of the lobby game to select
     */
    void selectLobbyGame(String gameName);

    /**
     * Requests the addition of a player to the selected lobby.
     *
     * @param color the color chosen by the player
     * @param name the name chosen by the player
     */
    void addPlayer(ColorType color, String name);

    /**
     * Notifies the server that the player is ready to start the game.
     */
    void readyToPlay();

    /**
     * Sends the selected player position to the server.
     *
     * @param position the selected position
     */
    void setPosition(Integer position);

    /**
     * Sends the cards chosen by the player to the server.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuilding the selected building cards
     */
    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding);

    /**
     * Sends a ping message to the server to keep the connection alive.
     */
    void ping();

    /**
     * Requests the creation of a new game lobby on the server.
     *
     * @param gameParameters the parameters of the lobby to create
     */
    void addNewGameLobby(GameParameters gameParameters);

    /**
     * Requests reconnection to a game using the specified player totem and game identifier.
     *
     * @param totem the totem identifying the reconnecting player
     * @param gameId the identifier of the game lobby
     */
    void reconnect(Totem totem, String gameId);

    /**
     * Requests the list of players currently present in the selected lobby.
     */
    void showPlayersInLobby();

    /**
     * Requests disconnection from the current game or lobby.
     */
    void disconnectFromPlay();

    /**
     * Requests leaderboard results from the server.
     *
     * @param numOfPlayer the maximum number of leaderboard entries to retrieve
     */
    void showLeaderBoard(Integer numOfPlayer);
}
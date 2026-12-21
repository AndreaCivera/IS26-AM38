package it.polimi.ingsw.am38.network.message;

/**
 * Represents a client message requesting the list of players in the selected lobby.
 *
 * <p>This message is sent by the client when it wants to retrieve the players
 * currently present in the lobby selected by the connection. The server responds
 * with an update containing each player's totem and current state.</p>
 */
public class ShowPlayerInLobbyMessage extends ClientMessage {
}
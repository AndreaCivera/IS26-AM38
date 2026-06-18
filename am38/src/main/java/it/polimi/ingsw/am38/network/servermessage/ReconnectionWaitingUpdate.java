package it.polimi.ingsw.am38.network.servermessage;

/**
 * Represents a server update indicating that reconnection activation is pending.
 *
 * <p>This message is sent to a client that has technically reconnected to the server,
 * but is still waiting for the game-side reconnection flow to complete. The client
 * can use this update to show a waiting state until the reconnection is accepted and
 * the current game state is restored.</p>
 */
public class ReconnectionWaitingUpdate extends ServerMessage {
}
package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;

/**
 * Represents an event requesting the addition of a socket-connected player to a lobby.
 *
 * <p>This event is produced when a client using a TCP socket asks to join a lobby
 * as a player. It contains the selected player color, the chosen player name and
 * the socket client handler associated with the client connection.</p>
 */
public class AddSocketPlayer extends GameEvent {
    private final ColorType color;
    private final String playerName;
    private final SocketClientHandler socketClientHandler;

    /**
     * Creates a new add-socket-player event.
     *
     * @param color the color chosen by the player
     * @param playerName the name chosen by the player
     * @param socketClientHandler the socket client handler associated with the player
     */
    public AddSocketPlayer(ColorType color, String playerName, SocketClientHandler socketClientHandler) {
        this.socketClientHandler = socketClientHandler;
        this.color = color;
        this.playerName = playerName;
    }

    /**
     * Returns the socket client handler associated with the player.
     *
     * @return the socket client handler
     */
    public SocketClientHandler getSocketClientHandler() {
        return socketClientHandler;
    }

    /**
     * Returns the color chosen by the player.
     *
     * @return the selected color
     */
    public ColorType getColor() {
        return color;
    }

    /**
     * Returns the name chosen by the player.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }
}
package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.server.rmi.RmiClientHandler;

/**
 * Represents an event requesting the addition of an RMI-connected player to a lobby.
 *
 * <p>This event is produced when a client using RMI asks to join a lobby as a player.
 * It contains the selected player name, the chosen color, the RMI client handler
 * associated with the client and the callback used to send responses or updates
 * back to the client.</p>
 */
public class AddRmiPlayer extends GameEvent {
    private final String playerName;
    private final RmiClientHandler rmiClientHandler;
    private final ColorType color;
    private final Callback callback;

    /**
     * Creates a new add-RMI-player event.
     *
     * @param playerName the name chosen by the player
     * @param rmiClientHandler the RMI client handler associated with the player
     * @param color the color chosen by the player
     * @param callback the callback used to communicate with the RMI client
     */
    public AddRmiPlayer(String playerName, RmiClientHandler rmiClientHandler, ColorType color, Callback callback) {
        this.callback = callback;
        this.color = color;
        this.playerName = playerName;
        this.rmiClientHandler = rmiClientHandler;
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

    /**
     * Returns the RMI client handler associated with the player.
     *
     * @return the RMI client handler
     */
    public RmiClientHandler getRmiClientHandler() {
        return rmiClientHandler;
    }

    /**
     * Returns the callback used to communicate with the RMI client.
     *
     * @return the client callback
     */
    public Callback getCallback() {
        return callback;
    }
}
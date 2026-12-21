package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.List;
/**
 * Defines the operations exposed by the bidding trail to player-turn observers.
 * <p>
 * Implementations provide access to the current totem order, the action
 * associated with a player totem, and the order path used during turn handling.
 * </p>
 */
public interface IBiddingTrailListeningToPlayerTurn {
    /**
     * Returns the current order of totems.
     *
     * @return the ordered list of totems
     */
    List<Totem> getTotemsOrder();

    /**
     * Returns the action associated with the given totem.
     *
     * @param totem the totem whose action must be retrieved
     * @return the action associated with the given totem
     */
    Action getAction(Totem totem);

    /**
     * Places the given totem back into the order path.
     *
     * @param totem the totem to place back into the order path
     * @return the position assigned to the totem in the order path
     */
    int placeTotemBackToOrderPath(Totem totem);

    /**
     * Returns the order path used to manage turn order.
     *
     * @return the order path
     */
    OrderPath getOrderPath();
}
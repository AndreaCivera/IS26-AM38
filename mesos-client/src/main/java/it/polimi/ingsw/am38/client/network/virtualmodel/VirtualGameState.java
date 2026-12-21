package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the client-side virtual state of a game.
 *
 * <p>This class stores the game name, the current bidding trail, the cards on the
 * board, the virtual player hands and the current player turn order.</p>
 */
public class VirtualGameState {

    /**
     * The name of the game.
     */
    private String gameName;

    /**
     * The current virtual bidding trail.
     */
    private VirtualBiddingTrail biddingTrail;

    /**
     * The current virtual cardboard.
     */
    private VirtualCardOnBoard cardOnBoard;

    /**
     * The list of virtual player hands in the game.
     */
    private final List<VirtualPlayerHand> playerHands;

    /**
     * The current player turn order.
     */
    private List<VirtualPlayerTurn> totemsOrder;

    /**
     * Creates a virtual game state with the specified game data.
     *
     * @param gameName the game name
     * @param playerHands the list of virtual player hands
     * @param biddingTrail the virtual bidding trail
     * @param cardOnBoard the virtual cardboard
     */
    public VirtualGameState(String gameName, List<VirtualPlayerHand> playerHands, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.gameName = gameName;
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = playerHands;
    }

    /**
     * Creates an empty virtual game state.
     *
     * <p>The game name, bidding trail and cardboard are initialized to {@code null},
     * while the player hand list is initialized as empty.</p>
     */
    public VirtualGameState() {
        this.gameName = null;
        this.biddingTrail = null;
        this.cardOnBoard = null;
        this.playerHands = new ArrayList<>();
    }

    /**
     * Returns the game name.
     *
     * @return the game name
     */
    public String getGameName() {
        return gameName;
    }

    /**
     * Returns the current virtual bidding trail.
     *
     * @return the virtual bidding trail
     */
    public VirtualBiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    /**
     * Returns the current virtual cardboard.
     *
     * @return the virtual cardboard
     */
    public VirtualCardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    /**
     * Returns the virtual player hands.
     *
     * @return the list of virtual player hands
     */
    public List<VirtualPlayerHand> getPlayerHands() {
        return playerHands;
    }

    /**
     * Sets the game name.
     *
     * @param gameName the new game name
     */
    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    /**
     * Sets the current virtual bidding trail.
     *
     * @param biddingTrail the new virtual bidding trail
     */
    public void setBiddingTrail(VirtualBiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    /**
     * Sets the current virtual cardboard.
     *
     * @param cardOnBoard the new virtual cardboard
     */
    public void setCardOnBoard(VirtualCardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Updates this game state with the data received at game start.
     *
     * <p>The bidding trail and cardboard are copied from the specified start-game
     * virtual state.</p>
     *
     * @param startGameVirtualGameState the start-game virtual state to apply
     */
    public void add(StartGameVirtualGameState startGameVirtualGameState) {
        this.biddingTrail = startGameVirtualGameState.getBiddingTrail();
        this.cardOnBoard = startGameVirtualGameState.getCardOnBoard();
    }

    /**
     * Sets the current player turn order.
     *
     * @param totemsOrder the ordered list of virtual player turns
     */
    public void setTotemsOrder(List<VirtualPlayerTurn> totemsOrder) {
        this.totemsOrder = totemsOrder;
    }

    /**
     * Returns the current player turn order.
     *
     * @return the ordered list of virtual player turns
     */
    public List<VirtualPlayerTurn> getPlayerTurnOrder() {
        return totemsOrder;
    }

    /**
     * Returns the virtual totems in the current turn order.
     *
     * <p>If the turn order has not been initialized, an empty list is returned.</p>
     *
     * @return the ordered list of virtual totems
     */
    public List<VirtualTotem> getTotemInOrder() {
        List<VirtualTotem> totemsInOrder = new ArrayList<>();
        if (totemsOrder == null) return totemsInOrder;
        for (VirtualPlayerTurn playerTurn : totemsOrder) {
            totemsInOrder.add(playerTurn.getPlayerTotem());
        }
        return totemsInOrder;
    }
}
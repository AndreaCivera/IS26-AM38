package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the client-side virtual state of a game.
 * <p>
 * This class stores the game name, the current bidding trail, the cards
 * available on the board, the player hands and the current totem order.
 */
public class VirtualGameState{
    /**
     * Name of the game.
     */
    private String gameName;

    /**
     * Current virtual bidding trail.
     */
    private VirtualBiddingTrail biddingTrail;

    /**
     * Current virtual card board.
     */
    private VirtualCardOnBoard cardOnBoard;

    /**
     * List of virtual player hands in the game.
     */
    private final List<VirtualPlayerHand> playerHands;

    /**
     * Current order of totems used to determine turns.
     */
    private List<VirtualPlayerTurn>  totemsOrder;

    /**
     * Creates a virtual game state with the given game data.
     *
     * @param gameName the game name
     * @param playerHands the list of virtual player hands
     * @param biddingTrail the virtual bidding trail
     * @param cardOnBoard the virtual card board
     */
    public VirtualGameState(String gameName, List<VirtualPlayerHand> playerHands, VirtualBiddingTrail biddingTrail, VirtualCardOnBoard cardOnBoard) {
        this.gameName = gameName;
        this.biddingTrail = biddingTrail;
        this.cardOnBoard = cardOnBoard;
        this.playerHands = playerHands;
    }

    /**
     * Creates an empty virtual game state.
     * <p>
     * The game name, bidding trail and card board are initialized to
     * {@code null}, while the player hand list is initialized as empty.
     */
    public VirtualGameState(){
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
     * Returns the current virtual card board.
     *
     * @return the virtual card board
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
     * Sets the current virtual card board.
     *
     * @param cardOnBoard the new virtual card board
     */
    public void setCardOnBoard(VirtualCardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Updates this game state with the data received at game start.
     * <p>
     * The bidding trail and card board are copied from the given start-game
     * virtual state.
     *
     * @param startGameVirtualGameState the start-game virtual state to add
     */
    public void add(StartGameVirtualGameState startGameVirtualGameState) {
        this.biddingTrail = startGameVirtualGameState.getBiddingTrail();
        this.cardOnBoard = startGameVirtualGameState.getCardOnBoard();
    }

    /**
     * Sets the current totem order.
     *
     * @param totemsOrder the ordered list of virtual totems
     */
    public void setTotemsOrder(List<VirtualPlayerTurn> totemsOrder) {
        this.totemsOrder = totemsOrder;
    }

    /**
     * Returns the current totem order.
     *
     * @return the ordered list of virtual totems
     */
    public List<VirtualPlayerTurn> getPlayerTurnOrder() {
        return totemsOrder;
    }

    public List<VirtualTotem> getTotemInOrder() {
        List<VirtualTotem> totemsInOrder = new ArrayList<>();
        if (totemsOrder == null) return totemsInOrder;
        for (VirtualPlayerTurn playerTurn : totemsOrder) {
            totemsInOrder.add(playerTurn.getPlayerTotem());
        }
        return totemsInOrder;
    }
}
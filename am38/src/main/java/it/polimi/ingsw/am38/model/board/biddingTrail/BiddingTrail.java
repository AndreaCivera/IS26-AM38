package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Represents the bidding trail of the game.
 * <p>
 * The bidding trail is composed of several {@link BiddingCell}s, each associated
 * with an {@link Action}. During the game, players place their {@link Totem}s
 * on available cells in order to choose the corresponding action.
 * </p>
 *
 * <p>
 * The available cells depend on the number of players. The trail is initialized
 * through the {@link #init(GameConfiguration)} method, which creates the proper
 * set of cells according to the current game configuration.
 * </p>
 *
 * <p>
 * This class also manages the {@link OrderPath}, which is used to restore or
 * determine the order of totems between rounds.
 * </p>
 */
public class BiddingTrail implements IBiddingTrail {

    /**
     * The list of cells composing the bidding trail.
     */
    private List<BiddingCell> biddingCells;

    /**
     * The order path associated with this bidding trail.
     */
    private OrderPath orderPath;

    /**
     * Creates an empty bidding trail.
     * <p>
     * The list of bidding cells is initialized as empty, while the order path
     * is set to {@code null}. The actual game setup is performed by calling
     * {@link #init(GameConfiguration)}.
     * </p>
     */
    public BiddingTrail() {
        this.biddingCells = new ArrayList<>();
        this.orderPath = null;
    }

    /**
     * Adds a bidding cell that allows the player to take cards from the board rows.
     *
     * @param position the position of the cell on the bidding trail
     * @param bottomCards the number of cards that can be taken from the bottom row
     * @param UpperCards the number of cards that can be taken from the upper row
     */
    private void addCardCell(int position, int bottomCards, int UpperCards) {
        biddingCells.add(new BiddingCell(new Action(position, bottomCards, UpperCards)));
    }

    /**
     * Adds a bidding cell that grants food points.
     *
     * @param position the position of the cell on the bidding trail
     * @param food the number of food points granted by the cell
     */
    private void addFoodCell(int position, int food) {
        biddingCells.add(new BiddingCell(new Action(position, food)));
    }

    /**
     * Adds the base set of bidding cells.
     * <p>
     * These cells are always present, regardless of the number of players.
     * </p>
     */
    private void addBaseSet() {
        addCardCell(1, 1, 0); // B
        addCardCell(2, 0, 1); // C
        addCardCell(4, 1, 1); // E
        addCardCell(5, 0, 2); // F
    }

    /**
     * Adds the additional bidding cell used in games with at least three players.
     */
    private void addThreePlayerSet() {
        addCardCell(3, 2, 0); // D
    }

    /**
     * Adds the additional bidding cell used in games with at least four players.
     */
    private void addFourPlayerSet() {
        addCardCell(6, 1, 2); // G
    }

    /**
     * Adds the additional bidding cell used only in games with five players.
     */
    private void addFivePlayerSet() {
        addFoodCell(0, 3); // A
    }

    /**
     * Initializes the bidding trail according to the given game configuration.
     * <p>
     * The method clears any existing cells, creates the correct set of bidding
     * cells based on the number of players, sorts them by position, and initializes
     * the {@link OrderPath}.
     * </p>
     *
     * <p>
     * The initialized cells are:
     * <ul>
     *     <li>Base cells: always present;</li>
     *     <li>Three-player cell: added if the game has at least 3 players;</li>
     *     <li>Four-player cell: added if the game has at least 4 players;</li>
     *     <li>Five-player cell: added only if the game has exactly 5 players.</li>
     * </ul>
     * </p>
     *
     * @param gameConfiguration the configuration containing the number of players
     */
    @Override
    public void init(GameConfiguration gameConfiguration) {
        this.biddingCells = new ArrayList<>();

        int numPlayers = gameConfiguration.getNumOfPlayer();

        addBaseSet();

        if (numPlayers >= 3) {
            addThreePlayerSet();
        }
        if (numPlayers >= 4) {
            addFourPlayerSet();
        }
        if (numPlayers == 5) {
            addFivePlayerSet();
        }

        this.biddingCells.sort(Comparator.comparingInt(cell -> cell.getAction().getPosition()));

        this.orderPath = new OrderPath(numPlayers);
    }

    /**
     * Returns the bidding cell placed at the specified position.
     *
     * @param position the position to search for
     * @return the bidding cell at the given position, or {@code null} if no cell exists there
     */
    private BiddingCell getCell(int position) {
        for (BiddingCell cell : biddingCells) {
            if (cell.getAction().getPosition() == position) {
                return cell;
            }
        }
        return null;
    }

    /**
     * Places the specified totem on the bidding cell at the given position.
     * <p>
     * The position is considered valid only if a cell exists at that position
     * and the cell is free. A totem cannot be placed more than once on the
     * bidding trail.
     * </p>
     *
     * @param totem the totem to place
     * @param position the position of the target bidding cell
     *
     * @throws GameException if the selected position does not exist, is already occupied,
     *                       or if the given totem has already been placed
     */
    @Override
    public void placeTotem(Totem totem, int position) {
        BiddingCell selectedCell = getCell(position);

        if (selectedCell == null || !selectedCell.isFree()) {
            throw new GameException(
                    "The position you've chosen is not valid :D",
                    ErrorType.NO_VALID_POSITION,
                    totem
            );
        }

        for (BiddingCell cell : biddingCells) {
            if (!cell.isFree() && cell.getTotem().equals(totem)) {
                throw new GameException(
                        "This totem has already been placed",
                        ErrorType.NO_VALID_POSITION,
                        totem
                );
            }
        }

        selectedCell.placeTotem(totem);
    }

    /**
     * Returns the order of the totems currently placed on the bidding trail.
     * <p>
     * The order is determined by scanning the bidding cells in their current
     * sorted order and collecting the totems placed on occupied cells.
     * </p>
     *
     * @return a list containing the placed totems in bidding trail order
     */
    @Override
    public List<Totem> getTotemsOrder() {
        List<Totem> orderedTotems = new ArrayList<>();

        for (BiddingCell cell : biddingCells) {
            if (!cell.isFree()) {
                orderedTotems.add(cell.getTotem());
            }
        }

        return orderedTotems;
    }

    /**
     * Prepares the bidding trail for the next round.
     * <p>
     * This method removes all totems from the bidding cells and clears the
     * associated {@link OrderPath}, if it has been initialized.
     * </p>
     */
    public void setForNextRound() {
        for (BiddingCell cell : biddingCells) {
            cell.clear();
        }

        if (orderPath != null) {
            orderPath.clear();
        }
    }

    /**
     * Returns a copy of the list of bidding cells.
     * <p>
     * The returned list is a new {@link ArrayList}, so external code cannot
     * directly add or remove cells from the internal bidding trail list.
     * However, the {@link BiddingCell} objects themselves are not deep-copied.
     * </p>
     *
     * @return a copy of the bidding cell list
     */
    public List<BiddingCell> getBiddingCells() {
        return new ArrayList<>(biddingCells);
    }

    /**
     * Returns the action associated with the cell occupied by the specified totem.
     *
     * @param totem the totem whose action must be found
     * @return the action of the bidding cell occupied by the given totem
     *
     * @throws IllegalArgumentException if the given totem is not placed on any bidding cell
     */
    @Override
    public Action getAction(Totem totem) {
        for (BiddingCell cell : biddingCells) {
            if (!cell.isFree() && cell.getTotem().equals(totem)) {
                return cell.getAction();
            }
        }

        throw new IllegalArgumentException("No matching cell found");
    }

    /**
     * Returns the order path associated with this bidding trail.
     *
     * @return the order path, or {@code null} if the bidding trail has not been initialized yet
     */
    public OrderPath getOrderPath() {
        return orderPath;
    }

    /**
     * Places the specified totem back onto the order path.
     * <p>
     * This method delegates the placement logic to {@link OrderPath#placeTotem(Totem)}.
     * </p>
     *
     * @param totem the totem to place on the order path
     * @return the position assigned to the totem in the order path
     *
     * @throws IllegalStateException if the order path has not been initialized
     */
    public int placeTotemBackToOrderPath(Totem totem) {
        if (orderPath == null) {
            throw new IllegalStateException("Order path is not initialized");
        }

        return orderPath.placeTotem(totem);
    }

    /**
     * Handles the disconnection of a player.
     * <p>
     * If the disconnected player's totem is currently placed on the bidding trail,
     * it is removed from its cell, making that cell free again.
     * </p>
     *
     * @param totem the totem belonging to the disconnected player
     */
    public void playerDisconnected(Totem totem) {
        for (BiddingCell cell : biddingCells) {
            if (!cell.isFree()) {
                if (cell.getTotem().equals(totem)) {
                    cell.clear();
                }
            }
        }
    }
}
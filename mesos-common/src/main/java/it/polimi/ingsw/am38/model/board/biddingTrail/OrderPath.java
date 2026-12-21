package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents the order path used to determine the turn order of players.
 * <p>
 * The order path is composed of a fixed number of {@link OrderPathCell}s,
 * depending on the number of players in the game. Each cell may contain a
 * {@link Totem} and may grant a certain amount of {@link FoodPoint}s.
 * </p>
 *
 * <p>
 * Totems are placed on the first available cell of the path. The position of
 * a totem in the order path can be used to determine the order of play in the
 * following phase or round.
 * </p>
 */
public class OrderPath {

    /**
     * The cells composing the order path.
     * <p>
     * The array length corresponds to the number of players in the game.
     * </p>
     */
    private final OrderPathCell[] orderPathCells;

    /**
     * Creates an order path for the specified number of players.
     * <p>
     * The number of cells is equal to the number of players. Each cell is
     * initialized with the correct amount of food points according to the
     * player count.
     * </p>
     *
     * @param numOfPlayer the number of players in the game
     *
     * @throws IllegalArgumentException if the number of players is not between 2 and 5
     */
    public OrderPath(int numOfPlayer) {
        this.orderPathCells = new OrderPathCell[numOfPlayer];
        initCells(numOfPlayer);
    }

    /**
     * Initializes the cells of the order path according to the number of players.
     * <p>
     * The amount of food points assigned to each cell depends on the total
     * number of players:
     * </p>
     *
     * <ul>
     *     <li>2 players: 1, 0 food points;</li>
     *     <li>3 players: 2, 0, 0 food points;</li>
     *     <li>4 players: 2, 1, 0, 0 food points;</li>
     *     <li>5 players: 3, 1, 0, 0, 0 food points.</li>
     * </ul>
     *
     * @param numOfPlayer the number of players in the game
     *
     * @throws IllegalArgumentException if the number of players is not valid
     */
    private void initCells(int numOfPlayer) {
        switch (numOfPlayer) {
            case 2 -> {
                orderPathCells[0] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(0));
            }
            case 3 -> {
                orderPathCells[0] = new OrderPathCell(new FoodPoint(2));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
            }
            case 4 -> {
                orderPathCells[0] = new OrderPathCell(new FoodPoint(2));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[3] = new OrderPathCell(new FoodPoint(0));
            }
            case 5 -> {
                orderPathCells[0] = new OrderPathCell(new FoodPoint(3));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[3] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[4] = new OrderPathCell(new FoodPoint(0));
            }
            default -> throw new IllegalArgumentException("Invalid number of players");
        }
    }

    /**
     * Returns the order path cell at the specified index.
     *
     * @param index the index of the cell to retrieve
     * @return the order path cell at the given index
     *
     * @throws ArrayIndexOutOfBoundsException if the index is outside the bounds of the array
     */
    public OrderPathCell getOrderPathCell(int index) {
        return orderPathCells[index];
    }

    /**
     * Returns the number of cells in the order path.
     *
     * @return the number of cells in the order path
     */
    public Integer getNumOfCells() {
        return orderPathCells.length;
    }

    /**
     * Returns the index of the first free cell in the order path.
     * <p>
     * Cells are checked from the beginning of the path to the end. The first
     * cell that does not contain a totem is considered free.
     * </p>
     *
     * @return the index of the first free cell
     *
     * @throws IllegalStateException if no free cell is available
     */
    public Integer getFirstFreeIndex() {
        for (int i = 0; i < orderPathCells.length; i++) {
            if (orderPathCells[i].isFree()) {
                return i;
            }
        }

        throw new IllegalStateException("No free OrderPathCell found");
    }

    /**
     * Places the specified totem in the first free cell of the order path.
     * <p>
     * The method searches for the first available cell using
     * {@link #getFirstFreeIndex()}, places the totem there, and returns the
     * index where the totem has been placed.
     * </p>
     *
     * @param totem the totem to place in the order path
     * @return the index of the cell where the totem has been placed
     *
     * @throws IllegalStateException if no free cell is available
     */
    public int placeTotem(Totem totem) {
        int index = getFirstFreeIndex();
        orderPathCells[index].placeTotem(totem);
        return index;
    }

    /**
     * Checks whether the specified index is the last index of the order path.
     *
     * @param index the index to check
     * @return {@code true} if the given index is the last index of the order path,
     *         {@code false} otherwise
     */
    public boolean isLastIndex(int index) {
        return index == orderPathCells.length - 1;
    }

    /**
     * Clears all cells in the order path.
     * <p>
     * This method removes every totem currently placed on the order path,
     * making all cells free again.
     * </p>
     */
    public void clear() {
        for (OrderPathCell cell : orderPathCells) {
            cell.clear();
        }
    }
}
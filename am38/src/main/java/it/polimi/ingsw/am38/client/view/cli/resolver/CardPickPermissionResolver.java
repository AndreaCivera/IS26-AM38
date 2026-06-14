package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;

import java.util.Collections;
import java.util.List;

/**
 * Resolves and validates whether the current player can pick cards from the board.
 * <p>
 * This class checks the current player's bidding cell, the available card rows,
 * the player's food points, and builder discounts to determine whether a card
 * selection is allowed.
 */
public class CardPickPermissionResolver {

    /**
     * Session context used to access the current game state and player totem.
     */
    private final ClientSessionContext clientSessionContext;

    /**
     * Creates a new card pick permission resolver.
     *
     * @param clientSessionContext the session context used to access game and player data
     */
    public CardPickPermissionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

    /**
     * Validates a list of card picks against the current player's bidding cell.
     * <p>
     * The method checks whether the player is allowed to pick from the selected
     * rows and whether the number of selected cards does not exceed the amount
     * allowed by the bidding cell.
     *
     * @param picks the list of card picks to validate
     * @throws IllegalArgumentException if the list is {@code null} or the picks are not allowed
     * @throws IllegalStateException if the current game state or player position is not available
     */
    public void validatePicks(List<CardPickInput> picks) {
        if (picks == null) {
            throw new IllegalArgumentException("List of picks cannot be null");
        }

        VirtualBiddingCell currentCell = findCurrentPlayerBiddingCell();

        int upperAllowed = currentCell.getNumOfCardsFromUpperRow();
        int lowerAllowed = currentCell.getNumOfCardFromBottomRow();

        long upperPicks = picks.stream()
                .filter(pick -> pick.row() == CardRow.UPPER)
                .count();

        long lowerPicks = picks.stream()
                .filter(pick -> pick.row() == CardRow.LOWER)
                .count();

        if (upperAllowed == 0 && upperPicks > 0) {
            throw new IllegalArgumentException("You cannot pick from the upper row");
        }

        if (lowerAllowed == 0 && lowerPicks > 0) {
            throw new IllegalArgumentException("You cannot pick from the lower row");
        }

        if (upperPicks > upperAllowed) {
            throw new IllegalArgumentException("You cannot pick this many cards from the upper row");
        }

        if (lowerPicks > lowerAllowed) {
            throw new IllegalArgumentException("You cannot pick this many cards from the lower row");
        }
    }

    /**
     * Checks whether the current player has at least one valid card pick available.
     * <p>
     * A valid pick exists when the current bidding cell allows picking from a row
     * and that row contains at least one selectable card.
     *
     * @return {@code true} if at least one selectable card is available, {@code false} otherwise
     * @throws IllegalStateException if the current game state or player position is not available
     */
    public boolean hasAnyValidPickAvailable() {
        VirtualBiddingCell currentCell = findCurrentPlayerBiddingCell();

        int upperAllowed = currentCell.getNumOfCardsFromUpperRow();
        int lowerAllowed = currentCell.getNumOfCardFromBottomRow();

        if (upperAllowed > 0 && hasAnySelectableCardInRow(CardRow.UPPER)) {
            return true;
        }

        if (lowerAllowed > 0 && hasAnySelectableCardInRow(CardRow.LOWER)) {
            return true;
        }

        return false;
    }

    /**
     * Checks whether a card row contains at least one selectable card.
     *
     * @param row the row to inspect
     * @return {@code true} if the row contains at least one selectable card, {@code false} otherwise
     */
    private boolean hasAnySelectableCardInRow(CardRow row) {
        RowCards rowCards = getRowCards(row);

        for (CardId characterId : rowCards.characters()) {
            if (isSelectable(characterId)) {
                return true;
            }
        }

        for (CardId buildingId : rowCards.buildings()) {
            if (isSelectable(buildingId)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Checks whether a card can be selected by the current player.
     * <p>
     * Event cards cannot be selected, character cards are always selectable,
     * and building cards are selectable only if the current player can afford them.
     *
     * @param cardId the card identifier to check
     * @return {@code true} if the card is selectable, {@code false} otherwise
     */
    private boolean isSelectable(CardId cardId) {
        if (cardId == null) {
            return false;
        }

        if (CardId.isEvent(cardId)) {
            return false;
        }

        if (CardId.isCharacter(cardId)) {
            return true;
        }

        if (CardId.isBuilding(cardId)) {
            return canAffordBuilding(cardId);
        }

        return false;
    }

    /**
     * Checks whether the current player can afford a building card.
     * <p>
     * The final cost is computed by subtracting the player's builder discount
     * from the building food cost, without going below zero.
     *
     * @param buildingId the building card identifier to check
     * @return {@code true} if the current player can afford the building, {@code false} otherwise
     */
    private boolean canAffordBuilding(CardId buildingId) {
        if (buildingId == null || !CardId.isBuilding(buildingId)) {
            return false;
        }

        int playerFood = getCurrentPlayerFood();
        int buildingCost = CardId.getBuildingFoodCost(buildingId);
        int builderDiscount = getCurrentBuilderDiscount();

        int discountedCost = Math.max(0, buildingCost - builderDiscount);

        return playerFood >= discountedCost;
    }

    /**
     * Returns the current player's food points.
     *
     * @return the current player's food points
     * @throws IllegalStateException if the current player hand is not available
     */
    private int getCurrentPlayerFood() {
        VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();

        return currentPlayerHand
                .getScoringTable()
                .getFoodPoints()
                .getValue();
    }

    /**
     * Computes the total builder discount owned by the current player.
     *
     * @return the total discount provided by the player's builder cards
     * @throws IllegalStateException if the current player hand is not available
     */
    private int getCurrentBuilderDiscount() {
        VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();

        int totalDiscount = 0;

        for (CardId cardId : safeList(currentPlayerHand.getPlayerCard())) {
            if (cardId == null) {
                continue;
            }

            if (CardId.isCharacter(cardId)
                    && CardId.getCharacterType(cardId) == CharacterType.BUILDER) {
                totalDiscount += CardId.getBuildingDiscountPoint(cardId);
            }
        }

        return totalDiscount;
    }

    /**
     * Retrieves the cards belonging to the requested board row.
     *
     * @param row the card row to retrieve
     * @return the cards grouped by events, characters and buildings
     * @throws IllegalStateException if the requested row or board is not available
     * @throws IllegalArgumentException if the row is unknown
     */
    private RowCards getRowCards(CardRow row) {
        VirtualCardOnBoard cardOnBoard = getCardOnBoard();

        if (row == CardRow.UPPER) {
            VirtualUpperRow upperRow = cardOnBoard.getVirtualUpperRow();

            if (upperRow == null) {
                throw new IllegalStateException("Upper row is not available yet");
            }

            return new RowCards(
                    safeList(upperRow.getEvents()),
                    safeList(upperRow.getCharacters()),
                    safeList(upperRow.getBuildings())
            );
        }

        if (row == CardRow.LOWER) {
            VirtualBottomRow bottomRow = cardOnBoard.getVirtualBottomRow();

            if (bottomRow == null) {
                throw new IllegalStateException("Lower row is not available yet");
            }

            return new RowCards(
                    safeList(bottomRow.getEvents()),
                    safeList(bottomRow.getCharacters()),
                    safeList(bottomRow.getBuildings())
            );
        }

        throw new IllegalArgumentException("Unknown card row: " + row);
    }

    /**
     * Returns the virtual card board from the current game state.
     *
     * @return the virtual card board
     * @throws IllegalStateException if the game state or card board is not available
     */
    private VirtualCardOnBoard getCardOnBoard() {
        VirtualGameState gameState = clientSessionContext.getVirtualGameState();

        if (gameState == null) {
            throw new IllegalStateException("Game state not available yet");
        }

        VirtualCardOnBoard cardOnBoard = gameState.getCardOnBoard();

        if (cardOnBoard == null) {
            throw new IllegalStateException("Card board not available yet");
        }

        return cardOnBoard;
    }

    /**
     * Returns the virtual hand of the current player.
     *
     * @return the current player's virtual hand
     * @throws IllegalStateException if the game state is not available or the current player hand is not found
     */
    private VirtualPlayerHand getCurrentPlayerHand() {
        VirtualGameState gameState = clientSessionContext.getVirtualGameState();

        if (gameState == null) {
            throw new IllegalStateException("Game state not available yet");
        }

        return gameState.getPlayerHands()
                .stream()
                .filter(playerHand -> playerHand.getTotem().compare(clientSessionContext.getTotem()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Current player hand not found"));
    }

    /**
     * Finds the bidding cell currently occupied by the current player's totem.
     *
     * @return the bidding cell occupied by the current player
     * @throws IllegalStateException if the game state, totem, or bidding cell is not available
     */
    private VirtualBiddingCell findCurrentPlayerBiddingCell() {
        VirtualGameState gameState = clientSessionContext.getVirtualGameState();

        if (gameState == null) {
            throw new IllegalStateException("Game state not available yet");
        }

        if (clientSessionContext.getTotem() == null) {
            throw new IllegalStateException("Totem is not set yet");
        }

        return gameState.getBiddingTrail()
                .getBiddingCells()
                .stream()
                .filter(cell -> cell.getTotem() != null)
                .filter(cell -> cell.getTotem().compare(clientSessionContext.getTotem()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Your totem is not on the bidding trail"));
    }

    /**
     * Returns an empty list when the given card list is {@code null}.
     *
     * @param cards the card list to check
     * @return the original list, or an empty list if {@code cards} is {@code null}
     */
    private List<CardId> safeList(List<CardId> cards) {
        return cards == null ? Collections.emptyList() : cards;
    }

    /**
     * Groups the cards contained in a board row.
     *
     * @param events the event cards in the row
     * @param characters the character cards in the row
     * @param buildings the building cards in the row
     */
    private record RowCards(
            List<CardId> events,
            List<CardId> characters,
            List<CardId> buildings
    ) {
    }
}
package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.*;

/**
 * Validates whether the current client player is allowed to pick specific cards.
 *
 * <p>This resolver uses the current {@link ClientSessionContext} to inspect the
 * virtual game state, including the current player's bidding cell, available board
 * cards, owned cards and food points. It validates normal card-pick actions and
 * extra-card turn picks according to row limits and card selectability.</p>
 *
 * <p>Event cards are never selectable. Character cards are selectable by default,
 * while building cards are selectable only if the current player can afford their
 * discounted food cost.</p>
 */
public class CardPickPermissionResolver {

    private final ClientSessionContext clientSessionContext;

    /**
     * Creates a new card-pick permission resolver.
     *
     * @param clientSessionContext the client session context used to access the current virtual game state
     */
    public CardPickPermissionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

    /**
     * Validates a list of normal card picks for the current player.
     *
     * <p>The method checks that the list is not {@code null}, that no card is picked
     * more than once, that the number of selected cards respects the limits of the
     * current player's bidding cell and that each selected card is selectable.</p>
     *
     * @param picks the card picks to validate
     * @throws IllegalArgumentException if the picks are invalid
     * @throws IllegalStateException if the current player's bidding cell is not available
     */
    public void validatePicks(List<CardPickInput> picks) {
        if (picks == null) {
            throw new IllegalArgumentException("List of picks cannot be null");
        }

        validateNoDuplicatePicks(picks);

        Optional<VirtualBiddingCell> currentCellOpt = findCurrentPlayerBiddingCell();

        if (currentCellOpt.isEmpty()) {
            throw new IllegalStateException("Current player's bidding cell is not available");
        }

        VirtualBiddingCell currentCell = currentCellOpt.get();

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

        for (CardPickInput pick : picks) {
            validateSingleSelectablePick(pick);
        }
    }

    /**
     * Validates a card pick performed during an extra-card turn.
     *
     * <p>During an extra-card turn, the player may pick at most one card and only
     * from the upper row. If the list is empty, the method accepts it as a valid
     * no-pick choice.</p>
     *
     * @param picks the card picks to validate
     * @throws IllegalArgumentException if the picks are invalid for an extra-card turn
     */
    public void validateExtraCardPick(List<CardPickInput> picks) {
        if (picks == null) {
            throw new IllegalArgumentException("List of picks cannot be null");
        }

        if (picks.size() > 1) {
            throw new IllegalArgumentException("During the extra card turn you can pick at most one card");
        }

        if (picks.isEmpty()) {
            return;
        }

        CardPickInput pick = picks.getFirst();

        if (pick == null) {
            throw new IllegalArgumentException("Card pick cannot be null");
        }

        if (pick.row() != CardRow.UPPER) {
            throw new IllegalArgumentException("During the extra card turn you can only pick from the upper row");
        }

        validateSingleSelectablePick(pick);
    }

    /**
     * Indicates whether the current player has at least one valid normal pick available.
     *
     * <p>The method checks the current player's bidding cell limits and verifies
     * whether at least one selectable card is available in an allowed row.</p>
     *
     * @return {@code true} if at least one valid normal pick is available,
     *         {@code false} otherwise
     */
    public boolean hasAnyValidPickAvailable() {
        try {
            Optional<VirtualBiddingCell> currentCellOpt = findCurrentPlayerBiddingCell();

            if (currentCellOpt.isEmpty()) {
                return false;
            }

            VirtualBiddingCell currentCell = currentCellOpt.get();

            int upperAllowed = currentCell.getNumOfCardsFromUpperRow();
            int lowerAllowed = currentCell.getNumOfCardFromBottomRow();

            if (upperAllowed > 0 && hasAnySelectableCardInRow(CardRow.UPPER)) {
                return true;
            }

            return lowerAllowed > 0 && hasAnySelectableCardInRow(CardRow.LOWER);

        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Indicates whether the current player has at least one valid extra-card pick available.
     *
     * <p>Extra-card picks are valid only from the upper row, so this method checks
     * whether the upper row contains at least one selectable card.</p>
     *
     * @return {@code true} if at least one valid extra-card pick is available,
     *         {@code false} otherwise
     */
    public boolean hasAnyValidExtraCardPickAvailable() {
        try {
            return hasAnySelectableCardInRow(CardRow.UPPER);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Indicates whether the current player currently has a totem on the bidding trail.
     *
     * @return {@code true} if the current player's totem is present on the bidding trail,
     *         {@code false} otherwise
     */
    public boolean isCurrentPlayerOnBiddingTrail() {
        return findCurrentPlayerBiddingCell().isPresent();
    }

    /**
     * Validates that the list does not contain duplicate card picks.
     *
     * @param picks the card picks to inspect
     * @throws IllegalArgumentException if the same pick appears more than once
     */
    private void validateNoDuplicatePicks(List<CardPickInput> picks) {
        Set<CardPickInput> alreadyPicked = new HashSet<>();

        for (CardPickInput pick : picks) {
            if (!alreadyPicked.add(pick)) {
                throw new IllegalArgumentException("You cannot pick the same card twice");
            }
        }
    }

    /**
     * Validates a single card pick.
     *
     * <p>The method checks that the pick, row and index are valid, then resolves the
     * selected card and verifies whether it is selectable by the current player.</p>
     *
     * @param pick the card pick to validate
     * @throws IllegalArgumentException if the pick is invalid or the selected card cannot be picked
     */
    private void validateSingleSelectablePick(CardPickInput pick) {
        if (pick == null) {
            throw new IllegalArgumentException("Card pick cannot be null");
        }

        if (pick.row() == null) {
            throw new IllegalArgumentException("Card row is required");
        }

        if (pick.index() < 1) {
            throw new IllegalArgumentException("Card index must be greater than 0");
        }

        CardId selectedCard = getCardIdFromPick(pick);

        if (!isSelectable(selectedCard)) {
            if (selectedCard != null && CardId.isEvent(selectedCard)) {
                throw new IllegalArgumentException("Events cannot be picked");
            }

            if (selectedCard != null && CardId.isBuilding(selectedCard)) {
                throw new IllegalArgumentException("Not enough food to pick this building");
            }

            throw new IllegalArgumentException("Selected card cannot be picked");
        }
    }

    /**
     * Resolves the card identifier selected by a card pick.
     *
     * <p>The displayed card order is events first, followed by characters and then
     * buildings. The one-based index from the input is mapped to the corresponding
     * card in that order.</p>
     *
     * @param pick the card pick to resolve
     * @return the selected card identifier
     * @throws IllegalArgumentException if the card index does not match any card in the selected row
     */
    private CardId getCardIdFromPick(CardPickInput pick) {
        RowCards rowCards = getRowCards(pick.row());

        int eventCount = rowCards.events().size();
        int characterCount = rowCards.characters().size();
        int buildingCount = rowCards.buildings().size();

        if (pick.index() <= eventCount) {
            return rowCards.events().get(pick.index() - 1);
        }

        int characterIndex = pick.index() - eventCount - 1;

        if (characterIndex >= 0 && characterIndex < characterCount) {
            return rowCards.characters().get(characterIndex);
        }

        int buildingIndex = pick.index() - eventCount - characterCount - 1;

        if (buildingIndex >= 0 && buildingIndex < buildingCount) {
            return rowCards.buildings().get(buildingIndex);
        }

        throw new IllegalArgumentException("Invalid card index: " + pick.index());
    }

    /**
     * Indicates whether a row contains at least one card selectable by the current player.
     *
     * <p>Only character and building cards are checked, because event cards are not selectable.</p>
     *
     * @param row the row to inspect
     * @return {@code true} if the row contains at least one selectable card,
     *         {@code false} otherwise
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
     * Indicates whether the specified card can be selected by the current player.
     *
     * <p>Event cards are not selectable. Character cards are always selectable.
     * Building cards are selectable only if the player can afford them.</p>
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
     * Indicates whether the current player can afford a building card.
     *
     * <p>The effective cost is computed by subtracting the current builder discount
     * from the building food cost, with a minimum cost of zero.</p>
     *
     * @param buildingId the building card identifier
     * @return {@code true} if the current player has enough food to pay the discounted cost,
     *         {@code false} otherwise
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
     * @return the current player's food point value
     * @throws IllegalStateException if the current player hand cannot be found
     */
    private int getCurrentPlayerFood() {
        VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();

        return currentPlayerHand
                .getScoringTable()
                .getFoodPoints()
                .getValue();
    }

    /**
     * Computes the total building discount provided by the current player's builder cards.
     *
     * @return the current total builder discount
     * @throws IllegalStateException if the current player hand cannot be found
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
     * Returns the cards available in the specified row.
     *
     * @param row the card row to retrieve
     * @return the cards grouped as events, characters and buildings
     * @throws IllegalStateException if the board or requested row is not available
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
     * Returns the current virtual cardboard.
     *
     * @return the current virtual cardboard
     * @throws IllegalStateException if the game state or cardboard is not available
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
     * @throws IllegalStateException if the game state, player hands or current player hand are not available
     */
    private VirtualPlayerHand getCurrentPlayerHand() {
        VirtualGameState gameState = clientSessionContext.getVirtualGameState();

        if (gameState == null) {
            throw new IllegalStateException("Game state not available yet");
        }

        if (gameState.getPlayerHands() == null) {
            throw new IllegalStateException("Player hands not available yet");
        }

        return gameState.getPlayerHands()
                .stream()
                .filter(Objects::nonNull)
                .filter(playerHand -> playerHand.getTotem() != null)
                .filter(playerHand -> isCurrentPlayerTotem(playerHand.getTotem()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Current player hand not found"));
    }

    /**
     * Finds the bidding cell currently occupied by the local player.
     *
     * @return an optional containing the current player's bidding cell, or an empty optional if unavailable
     */
    private Optional<VirtualBiddingCell> findCurrentPlayerBiddingCell() {
        VirtualGameState gameState = clientSessionContext.getVirtualGameState();

        if (gameState == null
                || gameState.getBiddingTrail() == null
                || gameState.getBiddingTrail().getBiddingCells() == null) {
            return Optional.empty();
        }

        return gameState.getBiddingTrail()
                .getBiddingCells()
                .stream()
                .filter(Objects::nonNull)
                .filter(cell -> isCurrentPlayerTotem(cell.getTotem()))
                .findFirst();
    }

    /**
     * Indicates whether the specified virtual totem represents the current local player.
     *
     * @param virtualTotem the virtual totem to compare with the local player's totem
     * @return {@code true} if the specified virtual totem represents the current player,
     *         {@code false} otherwise
     */
    private boolean isCurrentPlayerTotem(VirtualTotem virtualTotem) {
        if (virtualTotem == null || clientSessionContext.getTotem() == null) {
            return false;
        }

        return virtualTotem.compare(clientSessionContext.getTotem());
    }

    /**
     * Returns a non-null list for the specified card list.
     *
     * @param cards the card list to normalize
     * @return {@link Collections#emptyList()} if {@code cards} is {@code null},
     *         otherwise the original list
     */
    private List<CardId> safeList(List<CardId> cards) {
        return cards == null ? Collections.emptyList() : cards;
    }

    /**
     * Groups the cards of a board row by display category.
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
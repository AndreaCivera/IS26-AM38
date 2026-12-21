package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;

import java.util.Collections;
import java.util.List;

/**
 * Resolves card selections made from the CLI.
 *
 * <p>This class uses the current virtual game state stored in the
 * {@link ClientSessionContext} to map a card row and a visible CLI index to the
 * corresponding card on the board.</p>
 *
 * <p>Event cards cannot be selected. Character cards are selectable directly,
 * while building cards are selectable only if the current player has enough food
 * points after applying the available builder discount.</p>
 */
public class CardSelectionResolver {

    /**
     * Session context used to access the current game state and player data.
     */
    private final ClientSessionContext clientSessionContext;

    /**
     * Creates a new card selection resolver.
     *
     * @param clientSessionContext the session context used to access game and player data
     */
    public CardSelectionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

    /**
     * Resolves a card selection using the cardboard available in the current
     * virtual game state.
     *
     * @param cardRow the row from which the card is selected
     * @param index the visible CLI index of the selected card
     * @return the resolved card selection
     * @throws IllegalStateException if the game state or cardboard is not available
     * @throws IllegalArgumentException if the selected row, index or card is invalid
     */
    public CardSelection resolveCardSelection(CardRow cardRow, int index) {
        VirtualGameState state = clientSessionContext.getVirtualGameState();

        if (state == null) {
            throw new IllegalStateException("Game State not available yet");
        }

        VirtualCardOnBoard cardOnBoard = state.getCardOnBoard();

        if (cardOnBoard == null) {
            throw new IllegalStateException("Card board not available yet");
        }

        return resolveCardSelection(cardOnBoard, cardRow, index);
    }

    /**
     * Resolves a card selection from the specified board, row and visible CLI index.
     *
     * <p>The visible card order is events first, followed by characters and then
     * buildings. Event cards are rejected. Character cards are returned as selected
     * character cards. Building cards are returned as selected building cards only
     * if the current player can afford them.</p>
     *
     * @param cardOnBoard the cardboard containing the selected row
     * @param cardRow the row from which the card is selected
     * @param index the visible CLI index of the selected card
     * @return the resolved card selection
     * @throws IllegalArgumentException if the board, row, index or selected card is invalid
     */
    public CardSelection resolveCardSelection(VirtualCardOnBoard cardOnBoard, CardRow cardRow, int index) {
        if (cardOnBoard == null) {
            throw new IllegalArgumentException("Card board is not available yet");
        }

        if (cardRow == null) {
            throw new IllegalArgumentException("Card row is required");
        }

        if (index < 1) {
            throw new IllegalArgumentException("Card index must be greater than 0");
        }

        RowCards rowCards = getRowCards(cardOnBoard, cardRow);

        int eventCount = rowCards.events().size();
        int characterCount = rowCards.characters().size();
        int buildingCount = rowCards.buildings().size();

        if (index <= eventCount) {
            throw new IllegalArgumentException("Events cannot be picked");
        }

        int characterIndex = index - eventCount - 1;

        if (characterIndex < characterCount) {
            CardId selected = rowCards.characters().get(characterIndex);
            return CardSelection.character(new CardDTO(selected));
        }

        int buildingIndex = index - eventCount - characterCount - 1;

        if (buildingIndex >= 0 && buildingIndex < buildingCount) {
            CardId selected = rowCards.buildings().get(buildingIndex);

            if (!canAffordBuilding(selected)) {
                throw new IllegalArgumentException("Not enough food to pick this building");
            }

            return CardSelection.building(new CardDTO(selected));
        }

        throw new IllegalArgumentException("Invalid card index: " + index);
    }

    /**
     * Indicates whether the current player can afford the specified building card.
     *
     * <p>The effective cost is computed by subtracting the current builder discount
     * from the building food cost, with a minimum cost of zero.</p>
     *
     * @param buildingId the building card identifier to check
     * @return {@code true} if the player can afford the building,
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
     * Computes the total builder discount currently available to the player.
     *
     * <p>The discount is computed by summing the building discount values provided
     * by the current player's builder character cards.</p>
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
     * Retrieves the cards belonging to the requested row.
     *
     * @param cardOnBoard the cardboard containing the row
     * @param cardRow the row to retrieve
     * @return the row cards grouped by events, characters and buildings
     * @throws IllegalArgumentException if the row is unavailable or unknown
     */
    private RowCards getRowCards(VirtualCardOnBoard cardOnBoard, CardRow cardRow) {
        if (cardRow == CardRow.UPPER) {
            VirtualUpperRow upperRow = cardOnBoard.getVirtualUpperRow();

            if (upperRow == null) {
                throw new IllegalArgumentException("Upper row is not available yet");
            }

            return new RowCards(
                    safeList(upperRow.getEvents()),
                    safeList(upperRow.getCharacters()),
                    safeList(upperRow.getBuildings())
            );
        }

        if (cardRow == CardRow.LOWER) {
            VirtualBottomRow bottomRow = cardOnBoard.getVirtualBottomRow();

            if (bottomRow == null) {
                throw new IllegalArgumentException("Bottom row is not available yet");
            }

            return new RowCards(
                    safeList(bottomRow.getEvents()),
                    safeList(bottomRow.getCharacters()),
                    safeList(bottomRow.getBuildings())
            );
        }

        throw new IllegalArgumentException("Unknown card row: " + cardRow);
    }

    /**
     * Returns the current player's virtual hand.
     *
     * @return the current player's virtual hand
     * @throws IllegalStateException if the game state is not available or the current player hand is not found
     */
    private VirtualPlayerHand getCurrentPlayerHand() {
        VirtualGameState state = clientSessionContext.getVirtualGameState();

        if (state == null) {
            throw new IllegalStateException("Game State not available yet");
        }

        return state.getPlayerHands()
                .stream()
                .filter(playerHand -> playerHand.getTotem().compare(clientSessionContext.getTotem()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Current player hand not found"));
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
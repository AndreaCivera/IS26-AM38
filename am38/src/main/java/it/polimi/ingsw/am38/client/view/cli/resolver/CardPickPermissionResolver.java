package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;

import java.util.Collections;
import java.util.List;

public class CardPickPermissionResolver {

    private final ClientSessionContext clientSessionContext;

    public CardPickPermissionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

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

    private int getCurrentPlayerFood() {
        VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();

        return currentPlayerHand
                .getScoringTable()
                .getFoodPoints()
                .getValue();
    }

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

    private List<CardId> safeList(List<CardId> cards) {
        return cards == null ? Collections.emptyList() : cards;
    }

    private record RowCards(
            List<CardId> events,
            List<CardId> characters,
            List<CardId> buildings
    ) {
    }
}
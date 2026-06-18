package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.*;

public class CardPickPermissionResolver {

    private final ClientSessionContext clientSessionContext;

    public CardPickPermissionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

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

    public boolean hasAnyValidExtraCardPickAvailable() {
        try {
            return hasAnySelectableCardInRow(CardRow.UPPER);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public boolean isCurrentPlayerOnBiddingTrail() {
        return findCurrentPlayerBiddingCell().isPresent();
    }

    private void validateNoDuplicatePicks(List<CardPickInput> picks) {
        Set<CardPickInput> alreadyPicked = new HashSet<>();

        for (CardPickInput pick : picks) {
            if (!alreadyPicked.add(pick)) {
                throw new IllegalArgumentException("You cannot pick the same card twice");
            }
        }
    }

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

    private boolean isCurrentPlayerTotem(VirtualTotem virtualTotem) {
        if (virtualTotem == null || clientSessionContext.getTotem() == null) {
            return false;
        }

        return virtualTotem.compare(clientSessionContext.getTotem());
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
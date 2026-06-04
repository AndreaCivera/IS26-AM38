package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;

import java.util.Collections;
import java.util.List;

public class CardSelectionResolver {

    private final ClientSessionContext clientSessionContext;

    public CardSelectionResolver(ClientSessionContext clientSessionContext) {
        this.clientSessionContext = clientSessionContext;
    }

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
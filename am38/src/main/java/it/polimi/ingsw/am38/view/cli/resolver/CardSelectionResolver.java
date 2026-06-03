package it.polimi.ingsw.am38.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.view.ClientSessionContext;
import it.polimi.ingsw.am38.view.cli.input.CardRow;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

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

        if (index < 1) {
            throw new IllegalArgumentException("Card index must be greater than 0");
        }


        List<CardId> characters;
        List<CardId> buildings;
        List<CardId> events;

        if (cardRow == CardRow.UPPER) {
            VirtualUpperRow upperRow = cardOnBoard.getVirtualUpperRow();

            if (upperRow == null) {
                throw new IllegalArgumentException("Upper row is not available yet");
            }

            events = upperRow.getEvents();
            buildings = upperRow.getBuildings();
            characters = upperRow.getCharacters();

        } else {
            VirtualBottomRow bottomRow = cardOnBoard.getVirtualBottomRow();

            if (bottomRow == null) {
                throw new IllegalArgumentException("Bottom row is not available yet");
            }

            events = bottomRow.getEvents();
            buildings = bottomRow.getBuildings();
            characters = bottomRow.getCharacters();
        }

        int eventCount = events.size();
        int characterCount = characters.size();
        int buildingCount = buildings.size();

        if (index <= eventCount) {
            throw new IllegalArgumentException("Events cannot be picked");
        }

        int characterIndex = index - eventCount - 1;

        if (characterIndex < characterCount) {
            CardId selected = characters.get(characterIndex);
            return CardSelection.character(new CardDTO(selected));
        }

        int buildingIndex = index - eventCount - characterCount - 1;

        if (buildingIndex >= 0 && buildingIndex < buildingCount) {
            VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();

            CardId selected = buildings.get(buildingIndex);

            int playerFood = currentPlayerHand
                    .getScoringTable()
                    .getFoodPoints()
                    .getValue();

            int totalDiscountBuilding = 0;
            for (CardId cardId : currentPlayerHand.getPlayerCard()) {
                if (CardId.getCharacterType(cardId) == CharacterType.BUILDER){
                    totalDiscountBuilding += CardId.getBuildingDiscountPoint(cardId);
                }
            }

            int buildingCost = CardId.getBuildingFoodCost(selected);

            if (playerFood + totalDiscountBuilding < buildingCost) {
                throw new IllegalArgumentException("Not enough food to pick this building");
            }

            return CardSelection.building(new CardDTO(selected));
        }

        throw new IllegalArgumentException("Invalid card index: " + index);
    }

    private int countSelectableUpper(VirtualCardOnBoard cardOnBoard) {
        VirtualUpperRow upperRow = cardOnBoard.getVirtualUpperRow();
        if (upperRow == null) return 0;

        int selectableCharacters = upperRow.getCharacters().size();
        int selectableBuildings = countAffordableBuildings(upperRow.getBuildings());

        // events NON selezionabili
        return selectableCharacters + selectableBuildings;
    }

    private int countSelectableBottom(VirtualCardOnBoard cardOnBoard) {
        VirtualBottomRow bottomRow = cardOnBoard.getVirtualBottomRow();
        if (bottomRow == null) return 0;

        int selectableCharacters = bottomRow.getCharacters().size();
        int selectableBuildings = countAffordableBuildings(bottomRow.getBuildings());

        // events NON selezionabili
        return selectableCharacters + selectableBuildings;
    }

    private int countAffordableBuildings(List<CardId> buildingIds) {
        VirtualPlayerHand currentPlayerHand = getCurrentPlayerHand();
        int playerFood = currentPlayerHand.getScoringTable().getFoodPoints().getValue();

        int count = 0;
        for (CardId buildingId : buildingIds) {
            int cost = CardId.getBuildingFoodCost(buildingId);
            if (playerFood >= cost) {
                count++;
            }
        }
        return count;
    }

    private VirtualPlayerHand getCurrentPlayerHand() {
        VirtualGameState state = clientSessionContext.getVirtualGameState();

        if (state == null) {
            throw new IllegalStateException("Game State not available yet");
        }

        return state.getPlayerHands()
                .stream()
                .filter(x -> x.getTotem().compare(clientSessionContext.getTotem()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Current player hand not found"));
    }

    public boolean hasAnySelectableCard() {

        VirtualGameState state = clientSessionContext.getVirtualGameState();

        if (state == null || state.getCardOnBoard() == null) {
            return false;
        }

        VirtualCardOnBoard board = state.getCardOnBoard();

        return countSelectableUpper(board) > 0 || countSelectableBottom(board) > 0;
    }
}
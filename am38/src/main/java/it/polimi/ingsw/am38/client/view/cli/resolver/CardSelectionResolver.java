package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.model.card.CardId;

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
        
        validateCurrentActionCanBeSatisfied(cardOnBoard);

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

        if (characterIndex >= 0 && characterIndex < characterCount) {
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

            int buildingCost = CardId.getBuildingFoodCost(selected);

            if (playerFood < buildingCost) {
                throw new IllegalArgumentException("Not enough food to pick this building");
            }

            return CardSelection.building(new CardDTO(selected));
        }

        throw new IllegalArgumentException("Invalid card index: " + index);
    }

    private void validateCurrentActionCanBeSatisfied(VirtualCardOnBoard cardOnBoard) {
        VirtualGameState state = clientSessionContext.getVirtualGameState();

        if (state == null) {
            throw new IllegalStateException("Game State not available yet");
        }

        VirtualBiddingCell currentCell = getCurrentPlayerBiddingCell(state);

        // Se non riesco a ricostruire la cella corrente, non blocco qui
        if (currentCell == null) {
            return;
        }

        int requiredUpper = currentCell.getNumOfCardsFromUpperRow();
        int requiredBottom = currentCell.getNumOfCardFromBottomRow();

        int selectableUpper = countSelectableUpper(cardOnBoard);
        int selectableBottom = countSelectableBottom(cardOnBoard);

        boolean enoughUpper = selectableUpper >= requiredUpper;
        boolean enoughBottom = selectableBottom >= requiredBottom;

        if (!enoughUpper || !enoughBottom) {
            throw new IllegalArgumentException(
                    "Not enough selectable cards for this action. Pass the turn by sending empty lists."
            );
        }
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

    private VirtualBiddingCell getCurrentPlayerBiddingCell(VirtualGameState state) {
        if (state.getBiddingTrail() == null) {
            return null;
        }

        return state.getBiddingTrail()
                .getBiddingCells()
                .stream()
                .filter(cell ->
                        cell.getTotem() != null &&
                                cell.getTotem().compare(clientSessionContext.getTotem()))
                .findFirst()
                .orElse(null);
    }
}
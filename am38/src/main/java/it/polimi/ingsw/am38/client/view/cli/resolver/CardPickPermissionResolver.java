package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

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


}
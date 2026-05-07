package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

public class CardSelectionResolver {
    private final ClientStateView clientState;

    public CardSelectionResolver(ClientStateView clientState) {
        this.clientState = clientState;
    }

    public CardSelection resolveCardSelection(CardRow cardRow, int index){
        VirtualGameState state = clientState.getVirtualGameState();

        if(state == null){
            throw new IllegalStateException("Game State not available yet");
        }
        VirtualCardOnBoard cardOnBoard = state.getCardOnBoard();

        if(cardOnBoard == null){
            throw new IllegalStateException("Card board not available yet");
        }
        return resolveCardSelection(cardOnBoard, cardRow, index);
    }


    public CardSelection resolveCardSelection(VirtualCardOnBoard cardOnBoard, CardRow cardRow, int index){
        if(cardOnBoard == null){
            throw new IllegalArgumentException("Card board is not available yet");
        }
        if(index<1){
            throw new IllegalArgumentException("Card index must be greater than 0");
        }
        List<CardId> characters;
        List<CardId> buildings;
        List<CardId> events;

        if(cardRow == CardRow.UPPER){
            VirtualUpperRow upperRow = cardOnBoard.getVirtualUpperRow();

            if(upperRow == null){
                throw new IllegalArgumentException("Upper row is not available yet");
            }
            events = upperRow.getEvents();
            buildings = upperRow.getBuildings();
            characters = upperRow.getCharacters();
        }else{
            VirtualBottomRow bottomRow = cardOnBoard.getVirtualBottomRow();

            if(bottomRow == null){
                throw new IllegalArgumentException("Bottom row is not available yet");
            }
            events = bottomRow.getEvents();
            buildings = bottomRow.getBuildings();
            characters = bottomRow.getCharacters();
        }
        int eventCount = events.size();
        int characterCount = characters.size();
        int buildingCount = buildings.size();

        if(index <= eventCount){
            throw new IllegalArgumentException("Events cannot be picked");
        }
        int characterIndex = index - eventCount - 1;

        if(characterIndex>=0 && characterIndex<characterCount){
            CardId selected = characters.get(characterIndex);
            return CardSelection.character(new CardDTO(selected));
        }

        int buildingIndex = index - eventCount - characterCount -1;

        if(buildingIndex>=0 && buildingIndex<buildingCount){
            CardId selected = buildings.get(buildingIndex);
            return CardSelection.building(new CardDTO(selected));
        }
        throw new IllegalArgumentException("Invalid card index: " + index);
    }
}

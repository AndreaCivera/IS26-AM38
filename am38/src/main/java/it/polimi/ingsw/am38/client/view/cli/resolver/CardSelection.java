package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

/**
 * Represents the result of a card selection from the CLI.
 * <p>
 * A selection can contain selected character cards, selected building cards,
 * or both, depending on the command and resolver logic.
 *
 * @param selectedCharacters the selected character cards
 * @param selectedBuildings the selected building cards
 */
public record CardSelection( List<CardDTO> selectedCharacters,
                             List<CardDTO> selectedBuildings) {
    /**
     * Creates a card selection containing a single character card.
     *
     * @param card the selected character card
     * @return a card selection containing the given character card
     */
    public static CardSelection character(CardDTO card){
        return new CardSelection(List.of(card), List.of());
    }

    /**
     * Creates a card selection containing a single building card.
     *
     * @param card the selected building card
     * @return a card selection containing the given building card
     */
    public static CardSelection building(CardDTO card){
        return new CardSelection(List.of(), List.of(card));
    }
}
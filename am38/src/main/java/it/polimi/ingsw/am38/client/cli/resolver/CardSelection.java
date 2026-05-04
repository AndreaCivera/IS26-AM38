package it.polimi.ingsw.am38.client.cli.resolver;

import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.util.ArrayList;
import java.util.List;

public record CardSelection( List<CardDTO> selectedCharacters,
                             List<CardDTO> selectedBuildings) {
    public static CardSelection character(CardDTO card){
        return new CardSelection(List.of(card), List.of());
    }
    public static CardSelection building(CardDTO card){
        return new CardSelection(List.of(), List.of(card));
    }
}

package it.polimi.ingsw.am38.virtualview.DTO;

import java.util.Map;

public record PlayerHandDTO(
        TotemDTO totem,
        Integer foodPoints,
        Integer prestigePoints,
        Integer totalCharacters,
        Map<String, Integer> charactersByType,
        Map<String, Integer> inventionsByType,
        Integer shamanStars,
        Integer buildingDiscountPoints,
        ModifierDTO modifiers
) {
}

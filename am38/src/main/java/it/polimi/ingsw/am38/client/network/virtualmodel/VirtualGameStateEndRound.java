package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.*;
import java.util.stream.Stream;

public class VirtualGameStateEndRound {

    private final List<CardId> newUpperRow;
    private final List<CardId> newBottomRow;
    private final OptionalInt currentEra;
    private final List<PlayerPointDTO> playerPointDTOS;

    public VirtualGameStateEndRound(
            List<CardDTO> newUpperRowDTO,
            List<CardDTO> newBottomRowDTO,
            List<PlayerPointDTO> playerPointDTOS
    ) {
        this.newUpperRow = newUpperRowDTO.stream()
                .map(CardDTO::Id)
                .toList();

        this.newBottomRow = newBottomRowDTO.stream()
                .map(CardDTO::Id)
                .toList();

        this.currentEra = Stream.concat(newUpperRow.stream(), newBottomRow.stream())
                .mapToInt(CardId::getEra)
                .max();

        this.playerPointDTOS = playerPointDTOS;
    }

    public List<CardId> getNewUpperRow() {
        return newUpperRow;
    }

    public List<CardId> getNewBottomRow() {
        return newBottomRow;
    }

    public OptionalInt getCurrentEra() {
        return currentEra;
    }

    public List<CardId> getNewBuildings() {
        return newUpperRow.stream()
                .filter(CardId::isBuilding)
                .toList();
    }

    public List<CardId> getNewEvents() {
        return Stream.concat(newUpperRow.stream(), newBottomRow.stream())
                .filter(CardId::isEvent)
                .toList();
    }

    public List<CardId> getNewCharacters() {
        return Stream.concat(newUpperRow.stream(), newBottomRow.stream())
                .filter(CardId::isCharacter)
                .toList();
    }

    public Map<VirtualTotem, Integer> getNewFoodPoints() {
        Map<VirtualTotem, Integer> newFoodPoints = new HashMap<>();

        for (PlayerPointDTO dto : playerPointDTOS) {
            newFoodPoints.put(
                    DTOVirtualMapper.convertTo(dto.totem()),
                    dto.newFoodPoint()
            );
        }

        return newFoodPoints;
    }

    public Map<VirtualTotem, Integer> getNewPrestigePoints() {
        Map<VirtualTotem, Integer> newPrestigePoints = new HashMap<>();

        for (PlayerPointDTO dto : playerPointDTOS) {
            newPrestigePoints.put(
                    DTOVirtualMapper.convertTo(dto.totem()),
                    dto.newPrestigePoint()
            );
        }

        return newPrestigePoints;
    }

    public int getCurrentEraOrZero() {
        return currentEra.orElse(0);
    }

    public List<CardId> getUpperBuildings() {
        return newUpperRow.stream()
                .filter(CardId::isBuilding)
                .toList();
    }

    public List<CardId> getUpperEvents() {
        return newUpperRow.stream()
                .filter(CardId::isEvent)
                .toList();
    }

    public List<CardId> getUpperCharacters() {
        return newUpperRow.stream()
                .filter(CardId::isCharacter)
                .toList();
    }

    public List<CardId> getBottomBuildings() {
        return newBottomRow.stream()
                .filter(CardId::isBuilding)
                .toList();
    }

    public List<CardId> getBottomEvents() {
        return newBottomRow.stream()
                .filter(CardId::isEvent)
                .toList();
    }

    public List<CardId> getBottomCharacters() {
        return newBottomRow.stream()
                .filter(CardId::isCharacter)
                .toList();
    }
}

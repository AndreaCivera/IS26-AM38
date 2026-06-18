package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.*;
import java.util.stream.Stream;

/**
 * Represents the virtual game state data received at the end of a round.
 *
 * <p>This class stores the new upper and bottom card rows, computes the current
 * era from the cards contained in those rows and exposes the updated food and
 * prestige points for each player.</p>
 */
public class VirtualGameStateEndRound {

    /**
     * The card identifiers of the new upper row.
     */
    private final List<CardId> newUpperRow;

    /**
     * The card identifiers of the new bottom row.
     */
    private final List<CardId> newBottomRow;

    /**
     * The current era computed from the cards present in the new rows.
     */
    private final OptionalInt currentEra;

    /**
     * The updated player point values received at the end of the round.
     */
    private final List<PlayerPointDTO> playerPointDTOS;

    /**
     * Creates a new virtual end-round game state.
     *
     * <p>The received card DTOs are converted into card identifiers. The current era
     * is computed as the maximum era among all cards in the new upper and bottom rows.
     * If both rows are empty, the computed era is {@link OptionalInt#empty()}.</p>
     *
     * @param newUpperRowDTO the card DTOs of the new upper row
     * @param newBottomRowDTO the card DTOs of the new bottom row
     * @param playerPointDTOS the updated player point values
     */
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

    /**
     * Returns the current era computed from the new card rows.
     *
     * @return the current era, or an empty optional if no cards are available
     */
    public OptionalInt getCurrentEra() {
        return currentEra;
    }

    /**
     * Returns the updated food points for each player.
     *
     * @return a map associating each virtual totem with its updated food points
     */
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

    /**
     * Returns the updated prestige points for each player.
     *
     * @return a map associating each virtual totem with its updated prestige points
     */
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

    /**
     * Returns the building cards in the new upper row.
     *
     * @return the upper-row building cards
     */
    public List<CardId> getUpperBuildings() {
        return newUpperRow.stream()
                .filter(CardId::isBuilding)
                .toList();
    }

    /**
     * Returns the event cards in the new upper row.
     *
     * @return the upper-row event cards
     */
    public List<CardId> getUpperEvents() {
        return newUpperRow.stream()
                .filter(CardId::isEvent)
                .toList();
    }

    /**
     * Returns the character cards in the new upper row.
     *
     * @return the upper-row character cards
     */
    public List<CardId> getUpperCharacters() {
        return newUpperRow.stream()
                .filter(CardId::isCharacter)
                .toList();
    }

    /**
     * Returns the building cards in the new bottom row.
     *
     * @return the bottom-row building cards
     */
    public List<CardId> getBottomBuildings() {
        return newBottomRow.stream()
                .filter(CardId::isBuilding)
                .toList();
    }

    /**
     * Returns the event cards in the new bottom row.
     *
     * @return the bottom-row event cards
     */
    public List<CardId> getBottomEvents() {
        return newBottomRow.stream()
                .filter(CardId::isEvent)
                .toList();
    }

    /**
     * Returns the character cards in the new bottom row.
     *
     * @return the bottom-row character cards
     */
    public List<CardId> getBottomCharacters() {
        return newBottomRow.stream()
                .filter(CardId::isCharacter)
                .toList();
    }
}
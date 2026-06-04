package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class CardSelectionResolverTest {

    private CardSelectionResolver resolver;

    private CardId eventCard;
    private CardId characterCard;
    private CardId secondCharacterCard;

    @BeforeEach
    void setUp() {
        resolver = new CardSelectionResolver(new ClientSessionContext());

        eventCard = firstCardMatching(CardId::isEvent);
        characterCard = firstCardMatching(CardId::isCharacter);
        secondCharacterCard = secondCardMatching(CardId::isCharacter);
    }

    @Test
    void resolveUpperCharacterSelection() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(), List.of(characterCard)),
                bottom(List.of(), List.of(), List.of())
        );

        CardSelection selection = resolver.resolveCardSelection(board, CardRow.UPPER, 1);

        assertEquals(List.of(new CardDTO(characterCard)), selection.selectedCharacters());
        assertTrue(selection.selectedBuildings().isEmpty());
    }

    @Test
    void resolveLowerCharacterSelection() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(), List.of()),
                bottom(List.of(), List.of(), List.of(characterCard))
        );

        CardSelection selection = resolver.resolveCardSelection(board, CardRow.LOWER, 1);

        assertEquals(List.of(new CardDTO(characterCard)), selection.selectedCharacters());
        assertTrue(selection.selectedBuildings().isEmpty());
    }

    @Test
    void resolveCharacterAfterEventUsesVisibleIndex() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(eventCard), List.of(characterCard)),
                bottom(List.of(), List.of(), List.of())
        );

        CardSelection selection = resolver.resolveCardSelection(board, CardRow.UPPER, 2);

        assertEquals(List.of(new CardDTO(characterCard)), selection.selectedCharacters());
        assertTrue(selection.selectedBuildings().isEmpty());
    }

    @Test
    void resolveSecondCharacterAfterEventUsesVisibleIndex() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(eventCard), List.of(characterCard, secondCharacterCard)),
                bottom(List.of(), List.of(), List.of())
        );

        CardSelection selection = resolver.resolveCardSelection(board, CardRow.UPPER, 3);

        assertEquals(List.of(new CardDTO(secondCharacterCard)), selection.selectedCharacters());
        assertTrue(selection.selectedBuildings().isEmpty());
    }

    @Test
    void cannotPickEventFromUpperRow() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(eventCard), List.of(characterCard)),
                bottom(List.of(), List.of(), List.of())
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, 1)
        );

        assertEquals("Events cannot be picked", exception.getMessage());
    }

    @Test
    void cannotPickEventFromLowerRow() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(), List.of()),
                bottom(List.of(), List.of(eventCard), List.of(characterCard))
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.LOWER, 1)
        );

        assertEquals("Events cannot be picked", exception.getMessage());
    }

    @Test
    void invalidIndexZeroThrowsException() {
        VirtualCardOnBoard board = emptyBoard();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, 0)
        );

        assertEquals("Card index must be greater than 0", exception.getMessage());
    }

    @Test
    void invalidNegativeIndexThrowsException() {
        VirtualCardOnBoard board = emptyBoard();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, -1)
        );

        assertEquals("Card index must be greater than 0", exception.getMessage());
    }

    @Test
    void invalidTooLargeIndexThrowsException() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(), List.of(characterCard)),
                bottom(List.of(), List.of(), List.of())
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, 2)
        );

        assertEquals("Invalid card index: 2", exception.getMessage());
    }

    @Test
    void nullCardBoardThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(null, CardRow.UPPER, 1)
        );

        assertEquals("Card board is not available yet", exception.getMessage());
    }

    @Test
    void nullCardRowThrowsException() {
        VirtualCardOnBoard board = emptyBoard();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, null, 1)
        );

        assertEquals("Card row is required", exception.getMessage());
    }

    @Test
    void missingUpperRowThrowsException() {
        VirtualCardOnBoard board = board(
                null,
                bottom(List.of(), List.of(), List.of())
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, 1)
        );

        assertEquals("Upper row is not available yet", exception.getMessage());
    }

    @Test
    void missingBottomRowThrowsException() {
        VirtualCardOnBoard board = board(
                upper(List.of(), List.of(), List.of()),
                null
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.LOWER, 1)
        );

        assertEquals("Bottom row is not available yet", exception.getMessage());
    }

    @Test
    void nullListsAreTreatedAsEmptyLists() {
        VirtualUpperRow upperRow = upper(List.of(), List.of(), List.of());
        upperRow.setBuildings(null);
        upperRow.setEvents(null);
        upperRow.setCharacters(null);

        VirtualCardOnBoard board = board(
                upperRow,
                bottom(List.of(), List.of(), List.of())
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolveCardSelection(board, CardRow.UPPER, 1)
        );

        assertEquals("Invalid card index: 1", exception.getMessage());
    }

    private VirtualCardOnBoard emptyBoard() {
        return board(
                upper(List.of(), List.of(), List.of()),
                bottom(List.of(), List.of(), List.of())
        );
    }

    private VirtualCardOnBoard board(VirtualUpperRow upperRow, VirtualBottomRow bottomRow) {
        return new VirtualCardOnBoard(upperRow, bottomRow, 1, 0);
    }

    private VirtualUpperRow upper(List<CardId> buildings, List<CardId> events, List<CardId> characters) {
        return new VirtualUpperRow(buildings, events, characters);
    }

    private VirtualBottomRow bottom(List<CardId> buildings, List<CardId> events, List<CardId> characters) {
        return new VirtualBottomRow(buildings, events, characters);
    }

    private CardId firstCardMatching(Predicate<CardId> predicate) {
        return Arrays.stream(CardId.values())
                .filter(predicate)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing card id for test"));
    }

    private CardId secondCardMatching(Predicate<CardId> predicate) {
        return Arrays.stream(CardId.values())
                .filter(predicate)
                .skip(1)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing second card id for test"));
    }
}
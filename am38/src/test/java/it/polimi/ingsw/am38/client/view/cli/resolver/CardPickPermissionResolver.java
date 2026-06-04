package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class CardPickPermissionResolverTest {

    private ClientSessionContext sessionContext;
    private CardPickPermissionResolver resolver;

    private Totem currentTotem;
    private VirtualTotem currentVirtualTotem;

    private CardId characterCard;
    private CardId eventCard;
    private CardId buildingCard;
    private CardId builderCard;

    @BeforeEach
    void setUp() {
        sessionContext = new ClientSessionContext();
        resolver = new CardPickPermissionResolver(sessionContext);

        currentTotem = new Totem("Aurora", ColorType.YELLOW, BigInteger.ONE);
        currentVirtualTotem = virtualTotem(currentTotem);

        characterCard = firstCardMatching(CardId::isCharacter);
        eventCard = firstCardMatching(CardId::isEvent);
        buildingCard = firstCardMatching(CardId::isBuilding);
        builderCard = firstCardMatching(cardId ->
                CardId.isCharacter(cardId)
                        && CardId.getCharacterType(cardId) == CharacterType.BUILDER
                        && CardId.getBuildingDiscountPoint(cardId) > 0
        );

        sessionContext.setTotem(currentTotem);
    }

    @Test
    void validatePicksWithNullListThrowsException() {
        setGameState(1, 1, List.of(characterCard), List.of(), List.of(), List.of(), 0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.validatePicks(null)
        );

        assertEquals("List of picks cannot be null", exception.getMessage());
    }

    @Test
    void validateUpperPickWhenUpperIsAllowed() {
        setGameState(1, 0, List.of(characterCard), List.of(), List.of(), List.of(), 0, List.of());

        assertDoesNotThrow(() ->
                resolver.validatePicks(List.of(new CardPickInput(CardRow.UPPER, 1)))
        );
    }

    @Test
    void validateLowerPickWhenLowerIsAllowed() {
        setGameState(0, 1, List.of(), List.of(), List.of(characterCard), List.of(), 0, List.of());

        assertDoesNotThrow(() ->
                resolver.validatePicks(List.of(new CardPickInput(CardRow.LOWER, 1)))
        );
    }

    @Test
    void validateMixedPickWhenBothRowsAreAllowed() {
        setGameState(1, 1, List.of(characterCard), List.of(), List.of(characterCard), List.of(), 0, List.of());

        assertDoesNotThrow(() ->
                resolver.validatePicks(List.of(
                        new CardPickInput(CardRow.UPPER, 1),
                        new CardPickInput(CardRow.LOWER, 1)
                ))
        );
    }

    @Test
    void validateUpperPickWhenUpperIsNotAllowedThrowsException() {
        setGameState(0, 1, List.of(characterCard), List.of(), List.of(), List.of(), 0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.validatePicks(List.of(new CardPickInput(CardRow.UPPER, 1)))
        );

        assertEquals("You cannot pick from the upper row", exception.getMessage());
    }

    @Test
    void validateLowerPickWhenLowerIsNotAllowedThrowsException() {
        setGameState(1, 0, List.of(), List.of(), List.of(characterCard), List.of(), 0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.validatePicks(List.of(new CardPickInput(CardRow.LOWER, 1)))
        );

        assertEquals("You cannot pick from the lower row", exception.getMessage());
    }

    @Test
    void validateTooManyUpperPicksThrowsException() {
        setGameState(1, 0, List.of(characterCard), List.of(characterCard), List.of(), List.of(), 0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.validatePicks(List.of(
                        new CardPickInput(CardRow.UPPER, 1),
                        new CardPickInput(CardRow.UPPER, 2)
                ))
        );

        assertEquals("You cannot pick this many cards from the upper row", exception.getMessage());
    }

    @Test
    void validateTooManyLowerPicksThrowsException() {
        setGameState(0, 1, List.of(), List.of(), List.of(characterCard), List.of(characterCard), 0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> resolver.validatePicks(List.of(
                        new CardPickInput(CardRow.LOWER, 1),
                        new CardPickInput(CardRow.LOWER, 2)
                ))
        );

        assertEquals("You cannot pick this many cards from the lower row", exception.getMessage());
    }

    @Test
    void hasAnyValidPickAvailableReturnsTrueWhenAllowedUpperRowHasCharacter() {
        setGameState(1, 0, List.of(characterCard), List.of(), List.of(), List.of(), 0, List.of());

        assertTrue(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsTrueWhenAllowedLowerRowHasCharacter() {
        setGameState(0, 1, List.of(), List.of(), List.of(characterCard), List.of(), 0, List.of());

        assertTrue(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsFalseWhenOnlyUpperIsAllowedButOnlyLowerHasCharacter() {
        setGameState(1, 0, List.of(), List.of(), List.of(characterCard), List.of(), 0, List.of());

        assertFalse(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsFalseWhenOnlyEventsAreAvailable() {
        setGameState(1, 1, List.of(), List.of(), List.of(), List.of(), 0, List.of());
        setRows(
                List.of(eventCard),
                List.of(),
                List.of(),
                List.of(eventCard),
                List.of(),
                List.of()
        );

        assertFalse(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsFalseWhenAllowedRowsAreEmpty() {
        setGameState(1, 1, List.of(), List.of(), List.of(), List.of(), 0, List.of());

        assertFalse(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsTrueWhenBuildingIsAffordable() {
        int cost = CardId.getBuildingFoodCost(buildingCard);

        setGameState(1, 0, List.of(), List.of(buildingCard), List.of(), List.of(), cost, List.of());

        assertTrue(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void hasAnyValidPickAvailableReturnsFalseWhenBuildingIsNotAffordable() {
        int cost = CardId.getBuildingFoodCost(buildingCard);

        setGameState(1, 0, List.of(), List.of(buildingCard), List.of(), List.of(), Math.max(0, cost - 1), List.of());

        if (cost == 0) {
            assertTrue(resolver.hasAnyValidPickAvailable());
        } else {
            assertFalse(resolver.hasAnyValidPickAvailable());
        }
    }

    @Test
    void hasAnyValidPickAvailableReturnsTrueWhenBuilderDiscountMakesBuildingAffordable() {
        int cost = CardId.getBuildingFoodCost(buildingCard);
        int discount = CardId.getBuildingDiscountPoint(builderCard);
        int food = Math.max(0, cost - discount);

        setGameState(1, 0, List.of(), List.of(buildingCard), List.of(), List.of(), food, List.of(builderCard));

        assertTrue(resolver.hasAnyValidPickAvailable());
    }

    @Test
    void missingGameStateThrowsException() {
        ClientSessionContext emptyContext = new ClientSessionContext();
        emptyContext.setTotem(currentTotem);

        CardPickPermissionResolver emptyResolver = new CardPickPermissionResolver(emptyContext);

        assertThrows(IllegalStateException.class, emptyResolver::hasAnyValidPickAvailable);
    }

    @Test
    void missingTotemThrowsException() {
        sessionContext.setTotem(null);

        VirtualGameState gameState = new VirtualGameState(
                "game",
                List.of(),
                biddingTrail(cell(0, 1, 0, currentVirtualTotem)),
                cardBoard(List.of(characterCard), List.of(), List.of(), List.of())
        );

        sessionContext.setVirtualGameState(gameState);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                resolver::hasAnyValidPickAvailable
        );

        assertEquals("Totem is not set yet", exception.getMessage());
    }

    @Test
    void totemNotOnBiddingTrailThrowsException() {
        VirtualTotem otherTotem = virtualTotem(new Totem("Other", ColorType.ORANGE, BigInteger.TWO));

        VirtualGameState gameState = new VirtualGameState(
                "game",
                List.of(playerHand(currentVirtualTotem, 0, List.of())),
                biddingTrail(cell(0, 1, 0, otherTotem)),
                cardBoard(List.of(characterCard), List.of(), List.of(), List.of())
        );

        sessionContext.setVirtualGameState(gameState);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                resolver::hasAnyValidPickAvailable
        );

        assertEquals("Your totem is not on the bidding trail", exception.getMessage());
    }

    private void setGameState(int upperAllowed,
                              int lowerAllowed,
                              List<CardId> upperCharacters,
                              List<CardId> upperBuildings,
                              List<CardId> lowerCharacters,
                              List<CardId> lowerBuildings,
                              int playerFood,
                              List<CardId> playerCards) {
        VirtualGameState gameState = new VirtualGameState(
                "game",
                List.of(playerHand(currentVirtualTotem, playerFood, playerCards)),
                biddingTrail(cell(0, upperAllowed, lowerAllowed, currentVirtualTotem)),
                cardBoard(upperCharacters, upperBuildings, lowerCharacters, lowerBuildings)
        );

        sessionContext.setVirtualGameState(gameState);
    }

    private void setRows(List<CardId> upperEvents,
                         List<CardId> upperCharacters,
                         List<CardId> upperBuildings,
                         List<CardId> lowerEvents,
                         List<CardId> lowerCharacters,
                         List<CardId> lowerBuildings) {
        VirtualGameState gameState = sessionContext.getVirtualGameState();

        gameState.setCardOnBoard(new VirtualCardOnBoard(
                new VirtualUpperRow(upperBuildings, upperEvents, upperCharacters),
                new VirtualBottomRow(lowerBuildings, lowerEvents, lowerCharacters),
                1,
                upperEvents.size() + upperCharacters.size() + upperBuildings.size()
                        + lowerEvents.size() + lowerCharacters.size() + lowerBuildings.size()
        ));
    }

    private VirtualCardOnBoard cardBoard(List<CardId> upperCharacters,
                                         List<CardId> upperBuildings,
                                         List<CardId> lowerCharacters,
                                         List<CardId> lowerBuildings) {
        return new VirtualCardOnBoard(
                new VirtualUpperRow(upperBuildings, List.of(), upperCharacters),
                new VirtualBottomRow(lowerBuildings, List.of(), lowerCharacters),
                1,
                upperCharacters.size() + upperBuildings.size() + lowerCharacters.size() + lowerBuildings.size()
        );
    }

    private VirtualPlayerHand playerHand(VirtualTotem totem, int food, List<CardId> cards) {
        VirtualPlayerHand hand = new VirtualPlayerHand(
                totem,
                new VirtualScoringTable(
                        new FoodPoint(food),
                        new PrestigePoint(0),
                        new HashMap<CharacterType, Integer>(),
                        new HashMap<Invention, Integer>()
                )
        );

        hand.addAllCards(cards);

        return hand;
    }

    private VirtualBiddingCell cell(int position, int upperAllowed, int lowerAllowed, VirtualTotem totem) {
        return new VirtualBiddingCell(position, upperAllowed, lowerAllowed, 0, totem);
    }

    private VirtualBiddingTrail biddingTrail(VirtualBiddingCell... cells) {
        return new VirtualBiddingTrail(new ArrayList<>(List.of(cells)));
    }

    private VirtualTotem virtualTotem(Totem totem) {
        return new VirtualTotem(totem.getColor(), totem.getPlayerName());
    }

    private CardId firstCardMatching(Predicate<CardId> predicate) {
        return Arrays.stream(CardId.values())
                .filter(predicate)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing card id for test"));
    }
}
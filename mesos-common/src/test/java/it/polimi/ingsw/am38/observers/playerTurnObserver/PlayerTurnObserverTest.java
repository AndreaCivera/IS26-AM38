package it.polimi.ingsw.am38.observers.playerTurnObserver;

import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.observers.playerturn.ExtraPlayerTurnManager;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTurnObserverTest {

    // =========================================================
    // HELPERS
    // =========================================================

    private static PlayerTurnObserver createObserver(TestBuildingVisitor visitor) {
        PlayerTurnObserver observer = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(observer);
        observer.setExtraPlayerTurnManager(new FakeExtraPlayerTurnManager());
        return observer;
    }

    private static PlayerTurnObserver createObserver() {
        return createObserver(new TestBuildingVisitor());
    }

    private static int countCharacters(PlayerHand player) {
        return player.getScoringTable()
                .getNumOfCharactersMap()
                .values()
                .stream()
                .mapToInt(i -> i)
                .sum();
    }

    private static BiddingTrail createBiddingTrailWithTotem(Totem totem,
                                                            int position,
                                                            int numberOfPlayers) {
        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(numberOfPlayers, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(totem, position);
        return biddingTrail;
    }

    // =========================================================
    // TESTS - APPLY PLAYER TURN
    // =========================================================

    @Test
    void applyPlayerTurn_shouldApplyExtraShamanStarsOnDrawBuildingEffect() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(playerHand);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        int initialStars = playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS);

        observer.applyPlayerTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(
                initialStars + 3,
                playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS)
        );
    }

    @Test
    void applyPlayerTurn_withFoodActionAndSelectedCards_shouldThrowException() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(playerHand);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 0, 5));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        assertThrows(GameException.class, () ->
                observer.applyPlayerTurn(
                        new ArrayList<>(),
                        new ArrayList<>(List.of(building)),
                        totem
                )
        );
    }

    @Test
    void applyPlayerTurn_withFoodActionAndNoSelectedCards_shouldAddFood() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(playerHand);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 0, 5));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        int initialFood = playerHand.getScoringTable().getFoodPoints().getValue();

        observer.applyPlayerTurn(
                new ArrayList<>(),
                new ArrayList<>(),
                totem
        );

        assertEquals(
                initialFood + 6,
                playerHand.getScoringTable().getFoodPoints().getValue()
        );
    }

    @Test
    void applyPlayerTurn_shouldApplyInventorPairBonusOnDrawBeforeCharacters() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        Inventor existingInventor = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );
        existingInventor.onDrawFromCardOnBoard(playerHand);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(playerHand);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4
        );

        Inventor newInventor = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        int initialFood = playerHand.getScoringTable().getFoodPoints().getValue();

        observer.applyPlayerTurn(
                new ArrayList<>(List.of(newInventor)),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(
                initialFood + 4,
                playerHand.getScoringTable().getFoodPoints().getValue()
        );
    }

    @Test
    void applyPlayerTurn_whenCardOnBoardThrowsNoValidActionException_shouldWrapIntoGameException() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new ThrowingCardOnBoard());

        assertThrows(GameException.class, () ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), totem)
        );
    }

    @Test
    void applyPlayerTurn_shouldSelectCorrectPlayer() {
        Totem t1 = new Totem("P1", ColorType.BLACK);
        Totem t2 = new Totem("P2", ColorType.WHITE);

        PlayerHand p1 = new PlayerHand(t1);
        PlayerHand p2 = new PlayerHand(t2);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(p1);
        observer.addPlayerAsListener(p2);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(t2, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), t2)
        );
    }

    @Test
    void applyPlayerTurn_basicFlow_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), totem)
        );
    }

    @Test
    void applyPlayerTurn_fullFlow_shouldApplyBuildingsAndCharacters() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        Characters character = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        int initialStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
        int initialCharacters = countCharacters(player);

        observer.applyPlayerTurn(
                new ArrayList<>(List.of(character)),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(
                initialStars + 3,
                player.getModifierTable().get(ModifierKey.SHAMANSTARS)
        );

        assertEquals(initialCharacters + 1, countCharacters(player));
    }

    @Test
    void applyPlayerTurn_lastReturningPlayerShouldPayOneFoodIfPossible() {
        Totem firstTotem = new Totem("Player1", ColorType.BLACK);
        Totem lastTotem = new Totem("Player2", ColorType.WHITE);

        PlayerHand firstPlayer = new PlayerHand(firstTotem);
        PlayerHand lastPlayer = new PlayerHand(lastTotem);

        lastPlayer.getScoringTable().addFoodPoints(new FoodPoint(1));

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(firstPlayer);
        observer.addPlayerAsListener(lastPlayer);

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(firstTotem, 1);
        biddingTrail.placeTotem(lastTotem, 2);

        observer.addBiddingTrailAsListener(biddingTrail);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), firstTotem);

        int foodBeforeLastTurn = lastPlayer.getScoringTable().getFoodPoints().getValue();

        observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), lastTotem);

        assertEquals(
                foodBeforeLastTurn - 1,
                lastPlayer.getScoringTable().getFoodPoints().getValue()
        );
    }

    @Test
    void applyPlayerTurn_lastReturningPlayerShouldLosePrestigeIfHasNoFood() {
        Totem firstTotem = new Totem("Player1", ColorType.BLACK);
        Totem lastTotem = new Totem("Player2", ColorType.WHITE);

        PlayerHand firstPlayer = new PlayerHand(firstTotem);
        PlayerHand lastPlayer = new PlayerHand(lastTotem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(firstPlayer);
        observer.addPlayerAsListener(lastPlayer);

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(firstTotem, 1);
        biddingTrail.placeTotem(lastTotem, 2);

        observer.addBiddingTrailAsListener(biddingTrail);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), firstTotem);

        int prestigeBeforeLastTurn = lastPlayer.getScoringTable().getPrestigePoints().getValue();

        observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), lastTotem);

        assertEquals(
                prestigeBeforeLastTurn - 2,
                lastPlayer.getScoringTable().getPrestigePoints().getValue()
        );
    }

    @Test
    void applyPlayerTurn_withNullCharacters_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(null, new ArrayList<>(), totem)
        );
    }

    @Test
    void applyPlayerTurn_withNullBuildings_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(new ArrayList<>(), null, totem)
        );
    }

    @Test
    void applyPlayerTurn_withUnknownTotem_shouldThrowException() {
        Totem validTotem = new Totem("P1", ColorType.BLACK);
        Totem unknownTotem = new Totem("Unknown", ColorType.WHITE);

        PlayerHand player = new PlayerHand(validTotem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(unknownTotem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertThrows(GameException.class, () ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), unknownTotem)
        );
    }

    @Test
    void applyPlayerTurn_shouldRegisterOnDrawBuildingInObserver() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        observer.applyPlayerTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(
                3,
                player.getModifierTable().get(ModifierKey.SHAMANSTARS),
                "La building non è stata registrata/applicata correttamente"
        );
    }

    @Test
    void applyPlayerTurn_withOnlyCharactersAndNoBuildings_shouldBeAllowed() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        CapturingCardOnBoard cardOnBoard = new CapturingCardOnBoard();
        observer.addCardOnBoardAsListener(cardOnBoard);

        Characters character = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(
                        new ArrayList<>(List.of(character)),
                        new ArrayList<>(),
                        totem
                )
        );

        assertTrue(cardOnBoard.drawCalled);
        assertEquals(1, cardOnBoard.receivedCharacters.size());
        assertTrue(cardOnBoard.receivedBuildings.isEmpty());
    }

    @Test
    void applyPlayerTurn_withOnlyBuildingAndNoCharacters_shouldBeAllowed() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        CapturingCardOnBoard cardOnBoard = new CapturingCardOnBoard();
        observer.addCardOnBoardAsListener(cardOnBoard);

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(
                        new ArrayList<>(),
                        new ArrayList<>(List.of(building)),
                        totem
                )
        );

        assertTrue(cardOnBoard.drawCalled);
        assertTrue(cardOnBoard.receivedCharacters.isEmpty());
        assertEquals(1, cardOnBoard.receivedBuildings.size());
    }

    @Test
    void applyPlayerTurn_withEmptySelection_shouldDelegateValidationToCardOnBoard() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));

        CapturingCardOnBoard cardOnBoard = new CapturingCardOnBoard();
        observer.addCardOnBoardAsListener(cardOnBoard);

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), totem)
        );

        assertTrue(cardOnBoard.drawCalled);
        assertTrue(cardOnBoard.receivedCharacters.isEmpty());
        assertTrue(cardOnBoard.receivedBuildings.isEmpty());
    }

    @Test
    void applyPlayerTurn_withNoSelectedBuildings_shouldNotCheckBuildingFoodRequirement() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Characters character = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(
                        new ArrayList<>(List.of(character)),
                        new ArrayList<>(),
                        totem
                )
        );
    }

    @Test
    void applyPlayerTurn_withSelectedBuildingAndNotEnoughFood_shouldThrowException() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        int playerFood = player.getScoringTable().getFoodPoints().getValue();
        int builderDiscount = player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT);

        FoodPoint unaffordableCost = new FoodPoint(playerFood + builderDiscount + 1);

        Building expensiveBuilding = new BuildingOnDrawEffect(
                0,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                unaffordableCost,
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        assertThrows(GameException.class, () ->
                observer.applyPlayerTurn(
                        new ArrayList<>(),
                        new ArrayList<>(List.of(expensiveBuilding)),
                        totem
                )
        );
    }

    @Test
    void applyPlayerTurn_withMultipleBuildingsAndTotalCostExceedsFood_shouldThrowException() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);
        player.getScoringTable().addFoodPoints(new FoodPoint(5));

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building firstBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Building secondBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        assertThrows(GameException.class, () ->
                observer.applyPlayerTurn(
                        new ArrayList<>(),
                        new ArrayList<>(List.of(firstBuilding, secondBuilding)),
                        totem
                )
        );
    }

    @Test
    void applyPlayerTurn_withExtraCardModifierAndManager_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        player.getModifierTable().put(ModifierKey.EXTRACARD, true);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addBiddingTrailAsListener(createBiddingTrailWithTotem(totem, 2, 2));
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), totem)
        );
    }

    // =========================================================
    // TESTS - APPLY EXTRA CARD TURN
    // =========================================================

    @Test
    void applyExtraCardTurn_shouldApplySelectedOnDrawBuildingEffect() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(playerHand);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        int initialStars = playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS);

        observer.applyExtraCardTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(
                initialStars + 3,
                playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS)
        );
    }

    @Test
    void applyExtraCardTurn_withUnknownTotem_shouldThrowException() {
        Totem validTotem = new Totem("P1", ColorType.BLACK);
        Totem unknownTotem = new Totem("Unknown", ColorType.WHITE);

        PlayerHand player = new PlayerHand(validTotem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Characters character = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        assertThrows(GameException.class, () ->
                observer.applyExtraCardTurn(
                        new ArrayList<>(List.of(character)),
                        new ArrayList<>(),
                        unknownTotem
                )
        );
    }

    @Test
    void applyExtraCardTurn_withMultipleBuildingsAndEnoughFood_shouldPayTotalCost() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);
        player.getScoringTable().addFoodPoints(new FoodPoint(7));

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building firstBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        Building secondBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        observer.applyExtraCardTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(firstBuilding, secondBuilding)),
                totem
        );

        assertEquals(1, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void applyExtraCardTurn_withMultipleBuildings_shouldApplyBuilderDiscountToEachBuilding() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);
        player.getScoringTable().addFoodPoints(new FoodPoint(6));

        // Con il codice attuale il discount viene sommato al costo,
        // quindi per simulare uno sconto deve essere negativo.
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, -2);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building firstBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(5),
                CardId.TEST_UNIT
        );

        Building secondBuilding = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(4),
                CardId.TEST_UNIT
        );

        observer.applyExtraCardTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(firstBuilding, secondBuilding)),
                totem
        );

        // costi effettivi: 5 + (-2) = 3, 4 + (-2) = 2
        // totale = 5, food finale = 6 - 5 = 1
        assertEquals(1, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void applyExtraCardTurn_whenBuilderDiscountIsHigherThanBuildingCost_shouldPayZeroFood() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);
        player.getScoringTable().addFoodPoints(new FoodPoint(5));

        // Con il codice attuale il discount deve essere negativo
        // per ridurre il costo.
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, -10);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                new FoodPoint(3),
                CardId.TEST_UNIT
        );

        observer.applyExtraCardTurn(
                new ArrayList<>(),
                new ArrayList<>(List.of(building)),
                totem
        );

        assertEquals(5, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void applyExtraCardTurn_withOnlyCharacterAndNoBuilding_shouldBeAllowed() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = createObserver();
        observer.addPlayerAsListener(player);

        CapturingCardOnBoard cardOnBoard = new CapturingCardOnBoard();
        observer.addCardOnBoardAsListener(cardOnBoard);

        Characters character = new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        );

        assertDoesNotThrow(() ->
                observer.applyExtraCardTurn(
                        new ArrayList<>(List.of(character)),
                        new ArrayList<>(),
                        totem
                )
        );

        assertTrue(cardOnBoard.drawCalled);
        assertEquals(1, cardOnBoard.receivedCharacters.size());
        assertTrue(cardOnBoard.receivedBuildings.isEmpty());
    }

    @Test
    void applyExtraCardTurn_withOnlyBuildingAndNoCharacter_shouldBeAllowed() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = createObserver(visitor);

        observer.addPlayerAsListener(player);

        CapturingCardOnBoard cardOnBoard = new CapturingCardOnBoard();
        observer.addCardOnBoardAsListener(cardOnBoard);

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        assertDoesNotThrow(() ->
                observer.applyExtraCardTurn(
                        new ArrayList<>(),
                        new ArrayList<>(List.of(building)),
                        totem
                )
        );

        assertTrue(cardOnBoard.drawCalled);
        assertTrue(cardOnBoard.receivedCharacters.isEmpty());
        assertEquals(1, cardOnBoard.receivedBuildings.size());
    }

    // =========================================================
    // FAKES / STUBS
    // =========================================================

    private static class FakeExtraPlayerTurnManager implements ExtraPlayerTurnManager {
        Totem extraCardPlayer;
        boolean notifyNewOrderCalled = false;

        @Override
        public void setExtraCardPlayer(Totem extraCardPlayer) {
            this.extraCardPlayer = extraCardPlayer;
        }

    }

    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
            // do nothing
        }
    }

    private static class ThrowingCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
            throw new NoValidActionException("Invalid draw");
        }
    }

    private static class CapturingCardOnBoard extends CardOnBoard {
        boolean drawCalled = false;
        Action receivedAction;
        List<Characters> receivedCharacters;
        List<Building> receivedBuildings;

        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
            drawCalled = true;
            receivedAction = action;
            receivedCharacters = selectedCharacters;
            receivedBuildings = selectedBuildings;
        }
    }

    private static class TestBuildingVisitor implements IBuildingOnPlayVisitor {
        private PlayerTurnObserver playerTurnObserver;

        void setPlayerTurnObserver(PlayerTurnObserver playerTurnObserver) {
            this.playerTurnObserver = playerTurnObserver;
        }

        @Override
        public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
            playerTurnObserver.addBuildingAsListener(buildingOnDrawEffect);
        }

        @Override
        public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect) {
            // not needed
        }

        @Override
        public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect) {
            // not needed
        }
    }
}
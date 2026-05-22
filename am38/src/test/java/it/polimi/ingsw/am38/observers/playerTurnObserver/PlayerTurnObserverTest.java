package it.polimi.ingsw.am38.observers.playerTurnObserver;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTurnObserverTest {
    @Test
    void applyPlayerTurn_shouldApplyExtraShamanStarsOnDrawBuildingEffect(){
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver playerTurnObserver = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(playerTurnObserver);

        playerTurnObserver.addPlayerAsListener(playerHand);

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(totem,2);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );
        int initialStars = playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS);

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();
        buildings.add(building);

        playerTurnObserver.applyPlayerTurn(
                characters,
                buildings,
                totem
        );

        assertEquals(initialStars+3, playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS));
    }

    //Test visitor used to register on-draw buildings into PlayerTurnObserver
    private static class TestBuildingVisitor implements IBuildingOnPlayVisitor{
        private PlayerTurnObserver playerTurnObserver;

        void setPlayerTurnObserver(PlayerTurnObserver playerTurnObserver){
            this.playerTurnObserver = playerTurnObserver;
        }

        @Override
        public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
            playerTurnObserver.addBuildingAsListener(buildingOnDrawEffect);
        }

        @Override
        public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect) {
            //not needed
        }
        @Override
        public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect) {
            //not needed
        }
    }

    @Test
    void applyPlayerTurn_withFoodActionAndSelectedCards_shouldThrowException(){
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver playerTurnObserver = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(playerTurnObserver);

        playerTurnObserver.addPlayerAsListener(playerHand);

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(5, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(totem,0);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());
        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();
        buildings.add(building);

        assertThrows(GameException.class, () ->
                playerTurnObserver.applyPlayerTurn(
                        characters,
                        buildings,
                        totem
                )
        );
    }

    @Test
    void applyPlayerTurn_withFoodActionAndNoSelectedCards_shouldAddFood(){
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver playerTurnObserver = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(playerTurnObserver);

        playerTurnObserver.addPlayerAsListener(playerHand);

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(5, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(totem,0);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());

        int initialFood = playerHand.getScoringTable().getFoodPoints().getValue();
        System.out.println(initialFood);

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();

        playerTurnObserver.applyPlayerTurn(
                characters,
                buildings,
                totem
        );

        assertEquals(initialFood+6,  playerHand.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void applyExtraCardTurn_shouldApplySelectedOnDrawBuildingEffect(){
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver playerTurnObserver = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(playerTurnObserver);

        playerTurnObserver.addPlayerAsListener(playerHand);
        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4
        );

        int initialStars = playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS);

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();
        buildings.add(building);

        playerTurnObserver.applyExtraCardTurn(
                characters,
                buildings,
                totem
        );

        assertEquals(initialStars+3,   playerHand.getModifierTable().get(ModifierKey.SHAMANSTARS));
    }

    @Test
    void applyPlayerTurn_shouldApplyInventorPairBonusOnDrawBeforeCharacters(){
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand playerHand = new PlayerHand(totem);

        Inventor existingInventor = new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION);

        //Pre-load one inventor to simulate existing pair condition
        existingInventor.onDrawFromCardOnBoard(playerHand);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver playerTurnObserver = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(playerTurnObserver);

        playerTurnObserver.addPlayerAsListener(playerHand);
        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());

        BiddingTrail biddingTrail = new BiddingTrail();
        biddingTrail.init(new GameConfiguration(2, BigInteger.ONE, "game1", null));
        biddingTrail.placeTotem(totem,2);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        //Building effect should be applied before newly drawn characters
        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4
        );


        Inventor newInventor = new Inventor(1, Invention.NAVIGATION,CardId.INVENTOR_E1_NAVIGATION);

        int initialFood = playerHand.getScoringTable().getFoodPoints().getValue();

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();
        characters.add(newInventor);
        buildings.add(building);

        playerTurnObserver.applyPlayerTurn(
                characters,
                buildings,
                totem
        );

        assertEquals(initialFood+4,  playerHand.getScoringTable().getFoodPoints().getValue());

    }

    //Stub of CardOnBoard used to isolate PlayerTurnObserver logic
    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings){
            //do nothing
        }
    }

    private static class ThrowingCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings) {
            throw new NoValidActionException("Invalid draw");
        }
    }

    @Test
    void applyPlayerTurn_whenCardOnBoardThrowsNoValidActionException_shouldWrapIntoGameException() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);

        observer.addBiddingTrailAsListener(bt);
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

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(p1);
        observer.addPlayerAsListener(p2);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(t2, 2);

        observer.addBiddingTrailAsListener(bt);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), t2);

    }

    @Test
    void applyPlayerTurn_basicFlow_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);

        observer.addBiddingTrailAsListener(bt);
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
        PlayerTurnObserver observer = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(observer);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        // Setup bidding trail (azione senza food → draw carte)
        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);
        observer.addBiddingTrailAsListener(bt);

        // Building: aggiunge stelle sciamano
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
        int initialCharacters = player.getScoringTable().getNumOfCharactersMap().values().stream().mapToInt(i -> i).sum();

        List<Characters> characters = new ArrayList<>();
        characters.add(character);

        List<Building> buildings = new ArrayList<>();
        buildings.add(building);

        // ACT
        observer.applyPlayerTurn(characters, buildings, totem);

        // ASSERT

        assertEquals(initialStars + 3,
                player.getModifierTable().get(ModifierKey.SHAMANSTARS));

        int newCharacters = player.getScoringTable()
                .getNumOfCharactersMap()
                .values()
                .stream()
                .mapToInt(i -> i)
                .sum();

        assertEquals(initialCharacters + 1, newCharacters);
    }
    @Test
    void applyPlayerTurn_lastReturningPlayerShouldPayOneFoodIfPossible() {
        Totem firstTotem = new Totem("Player1", ColorType.BLACK);
        Totem lastTotem = new Totem("Player2", ColorType.WHITE);

        PlayerHand firstPlayer = new PlayerHand(firstTotem);
        PlayerHand lastPlayer = new PlayerHand(lastTotem);

        lastPlayer.getScoringTable().addFoodPoints(new FoodPoint(1));

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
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

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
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

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);

        observer.addBiddingTrailAsListener(bt);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertDoesNotThrow(() ->
                observer.applyPlayerTurn(null, new ArrayList<>(), totem)
        );
    }

    @Test
    void applyPlayerTurn_withNullBuildings_shouldNotThrow() {
        Totem totem = new Totem("P1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);

        observer.addBiddingTrailAsListener(bt);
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

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);

        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(unknownTotem, 2);

        observer.addBiddingTrailAsListener(bt);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertThrows(IllegalArgumentException.class, () ->
                observer.applyPlayerTurn(new ArrayList<>(), new ArrayList<>(), unknownTotem)
        );
    }

    @Test
    void applyExtraCardTurn_withUnknownTotem_shouldThrowException() {
        Totem validTotem = new Totem("P1", ColorType.BLACK);
        Totem unknownTotem = new Totem("Unknown", ColorType.WHITE);

        PlayerHand player = new PlayerHand(validTotem);

        PlayerTurnObserver observer = new PlayerTurnObserver(new TestBuildingVisitor());
        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        assertThrows(IllegalArgumentException.class, () ->
                observer.applyExtraCardTurn(new ArrayList<>(), new ArrayList<>(), unknownTotem)
        );
    }

    @Test
    void applyPlayerTurn_shouldRegisterOnDrawBuildingInObserver() {
        Totem totem = new Totem("Player1", ColorType.BLACK);
        PlayerHand player = new PlayerHand(totem);

        TestBuildingVisitor visitor = new TestBuildingVisitor();
        PlayerTurnObserver observer = new PlayerTurnObserver(visitor);
        visitor.setPlayerTurnObserver(observer);

        observer.addPlayerAsListener(player);
        observer.addCardOnBoardAsListener(new FakeCardOnBoard());

        // setup bidding → deve permettere draw
        BiddingTrail bt = new BiddingTrail();
        bt.init(new GameConfiguration(2, BigInteger.ONE, "g", null));
        bt.placeTotem(totem, 2);
        observer.addBiddingTrailAsListener(bt);

        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        List<Building> buildings = new ArrayList<>();
        buildings.add(building);

        // ACT
        observer.applyPlayerTurn(new ArrayList<>(), buildings, totem);

        // ASSERT:
        // se lo smistamento NON funziona → l'effetto non viene applicato
        assertEquals(3,
                player.getModifierTable().get(ModifierKey.SHAMANSTARS),
                "La building non è stata registrata/applicata correttamente");
    }
}

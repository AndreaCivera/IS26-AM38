package it.polimi.ingsw.am38.observers.playerTurnObserver;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.characters.Inventor;
import it.polimi.ingsw.am38.exceptions.NoValidDrawnCardException;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.utilities.Invention;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        biddingTrail.init(new GameConfiguration(2, 1, "game1"));
        biddingTrail.placeTotem(totem,2);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());

        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW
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
        biddingTrail.init(new GameConfiguration(5, 1, "game1"));
        biddingTrail.placeTotem(totem,0);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        playerTurnObserver.addCardOnBoardAsListener(new FakeCardOnBoard());
        Building building = new BuildingOnDrawEffect(
                2,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW
        );

        List<Characters> characters = new ArrayList<>();
        List<Building> buildings =  new ArrayList<>();
        buildings.add(building);

        assertThrows(NoValidDrawnCardException.class, () ->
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
        biddingTrail.init(new GameConfiguration(5, 1, "game1"));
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

        assertEquals(initialFood+3,  playerHand.getScoringTable().getFoodPoints().getValue());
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
                CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW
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
        biddingTrail.init(new GameConfiguration(2, 1, "game1"));
        biddingTrail.placeTotem(totem,2);
        playerTurnObserver.addBiddingTrailAsListener(biddingTrail);

        //Building effect should be applied before newly drawn characters
        Building building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW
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

        assertEquals(initialFood+3,  playerHand.getScoringTable().getFoodPoints().getValue());

    }

    //Stub of CardOnBoard used to isolate PlayerTurnObserver logic
    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings){
            //do nothing
        }
    }
}

package it.polimi.ingsw.am38.network.game.gamestate;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameStateTest {

    //FAKE VIEW
    private static class FakeVirtualView implements IVirtualView {
        @Override public void updateStartGame(GameStateDTO dto) {}
        @Override public void updateSetPosition(TotemDTO t, Integer p) {}
        @Override public void updateRoundEnded(GameStateEndRoundDTO dto, Integer r) {}
        @Override public void updateEndGame(ScoringResultsDTO dto) {}
        @Override public void updateChooseCard(TotemDTO t, List<CardDTO> c, Integer newFoodPoint, Integer newPrestigePoint) {}
        @Override public void updateGameException(GameException e) {}
        @Override public void updatePlayerDisconnected(TotemDTO t) {}
        @Override public void updatePlayerReconnected(TotemDTO t) {}
        @Override public void updateEventApplied(List<EventEffect> e, CardDTO c) {}

        @Override
        public void updateDatabaseScoring(List<GameResultEntry> scoringResults) {

        }
    }

    //FAKE BOARD
    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
        }
    }

    //FAKE OBSERVER
    private static class FakePlayerTurnObserver extends PlayerTurnObserver {

        int playerTurnCalls = 0;
        int extraTurnCalls = 0;

        public FakePlayerTurnObserver() {
            super(null);
        }

        @Override
        public void applyPlayerTurn(List<Characters> selectedCharacters,
                                    List<Building> selectedBuildings,
                                    Totem totem) {
            playerTurnCalls++;
        }

        @Override
        public void applyExtraCardTurn(List<Characters> selectedCharacters,
                                       List<Building> selectedBuildings,
                                       Totem totem) {
            extraTurnCalls++;
        }

        int drawRegistrations = 0;

        @Override
        public void addBuildingAsListener(BuildingOnDrawEffect b) {
            drawRegistrations++;
        }
    }

    //INIT GAME
    private GameState initGame() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        totems.add(new Totem("P1", ColorType.BLACK));
        totems.add(new Totem("P2", ColorType.WHITE));

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        FakeCardOnBoard fakeBoard = new FakeCardOnBoard();
        fakeBoard.init(config);

        gameState.setCardOnBoard(fakeBoard);

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 2);
        gameState.notifySetPosition(t2, 1);

        return gameState;
    }

    private GameState initGameState() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        totems.add(new Totem("P1", ColorType.BLACK));
        totems.add(new Totem("P2", ColorType.WHITE));

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);
        return gameState;
    }

    //INJECT OBSERVER
    private void injectObserver(GameState gameState, PlayerTurnObserver observer) throws Exception {
        Field f = GameState.class.getDeclaredField("playerTurnEnabler");
        f.setAccessible(true);
        f.set(gameState, observer);
    }

    private GameState initBasicGame() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        totems.add(new Totem("P1", ColorType.BLACK));
        totems.add(new Totem("P2", ColorType.WHITE));

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        return gameState;
    }
    //TURNO CORRETTO
    @Test
    void chooseCard_validTurn_callsPlayerTurn() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        Totem current = gameState.getBiddingTrail().getTotemsOrder().get(0);

        List<Characters> chars = new ArrayList<>();
        chars.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        gameState.notifyChooseCard(chars, new ArrayList<>(), current);

        assertEquals(1, fake.playerTurnCalls);
        assertEquals(0, fake.extraTurnCalls);
    }

    //TURNO SBAGLIATO
    @Test
    void chooseCard_wrongTurn_shouldThrow() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = gameState.getBiddingTrail().getTotemsOrder();
        Totem wrong = order.get(1);

        List<Characters> chars = new ArrayList<>();
        chars.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(chars, new ArrayList<>(), wrong)
        );

        assertEquals(0, fake.playerTurnCalls);
        assertEquals(0, fake.extraTurnCalls);
    }

    //AVANZAMENTO TURNO
    @Test
    void chooseCard_shouldAdvanceTurn_fromFirstToSecondPlayer() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first
        );

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(
                        List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                        new ArrayList<>(),
                        second
                )
        );

        assertEquals(2, fake.playerTurnCalls);
        assertEquals(0, fake.extraTurnCalls);
    }

    //EXTRA CARD VALIDA
    @Test
    void chooseCard_extraCard_valid_callsExtraTurn() throws Exception {
        GameState gameState = initGame();

        PlayerHand player = gameState.getPlayers().get(0);
        player.getModifierTable().put(ModifierKey.EXTRACARD, true);

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());
        Totem first = order.get(0);
        Totem second = order.get(1);

        // P1
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first);

        // P2
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                second);

        //EXTRA P1
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first);

        assertEquals(2, fake.playerTurnCalls);
        assertEquals(1, fake.extraTurnCalls);
    }

    //EXTRA CARD INVALIDA
    @Test
    void chooseCard_extraCard_invalidChoice_shouldThrowDuringExtraTurn() throws Exception {
        GameState gameState = initGame();

        PlayerHand playerWithExtraCard = gameState.getPlayers().get(0);
        playerWithExtraCard.getModifierTable().put(ModifierKey.EXTRACARD, true);

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        // turno normale P1
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first
        );

        // turno normale P2
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                second
        );

        // ora playerOrder è vuoto: alla prossima chooseCard viene attivato l'extra turn
        List<Characters> extraCharacters = List.of(
                new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)
        );

        List<Building> extraBuildings = new ArrayList<>();
        extraBuildings.add(null);

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(extraCharacters, extraBuildings, first)
        );

        assertEquals(2, fake.playerTurnCalls);
        assertEquals(0, fake.extraTurnCalls);
    }

    @Test
    void setPosition_validTurn_shouldWork() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        Totem t1 = new Totem("P1", ColorType.BLACK);
        Totem t2 = new Totem("P2", ColorType.WHITE);

        totems.add(t1);
        totems.add(t2);

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        // P1 è il primo → OK
        assertDoesNotThrow(() ->
                gameState.notifySetPosition(t1, 2)
        );
    }

    @Test
    void setPosition_wrongTurn_shouldThrow() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        Totem t1 = new Totem("P1", ColorType.BLACK);
        Totem t2 = new Totem("P2", ColorType.WHITE);

        totems.add(t1);
        totems.add(t2);

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(t2, 2)
        );
    }

    @Test
    void validRemainingPlayer_shouldUpdateCorrectly() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        Totem t1 = new Totem("P1", ColorType.BLACK);
        Totem t2 = new Totem("P2", ColorType.WHITE);

        totems.add(t1);
        totems.add(t2);

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        assertTrue(gameState.validRemainingPlayer());

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertFalse(gameState.validRemainingPlayer());
    }

    @Test
    void disconnectedPlayer_shouldRemoveFromOrder() {
        GameState gameState = initGame();

        Totem player = gameState.getPlayers().get(0).getTotem();

        gameState.notifyDisconnectedPlayer(player);

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), player)
        );
    }

    @Test
    void reconnection_shouldAllowPlayerToPlayAgainWhenHisTurnComes() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        gameState.notifyDisconnectedPlayer(first);

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(
                        List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                        new ArrayList<>(),
                        first
                )
        );

        gameState.notifyReconnection(first);

        // dopo la riconnessione first viene aggiunto in fondo.
        // Quindi prima gioca second.
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                second
        );

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(
                        List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                        new ArrayList<>(),
                        first
                )
        );

        assertEquals(2, fake.playerTurnCalls);
        assertEquals(0, fake.extraTurnCalls);
    }

    @Test
    void endRound_shouldNotThrow() {
        GameState gameState = initGame();

        assertDoesNotThrow(gameState::notifyEndRound
        );
    }


    @Test
    void setPosition_shouldRemovePlayerAfterAction() {
        GameState gameState = initBasicGame();

        Totem first = gameState.getPlayers().get(0).getTotem();

        gameState.notifySetPosition(first, 1);

        // lo stesso player non può giocare subito dopo
        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(first, 2)
        );
    }

    @Test
    void setPosition_allPlayers_shouldFinishPhase() {
        GameState gameState = initBasicGame();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertFalse(gameState.validRemainingPlayer());
    }

    @Test
    void setPosition_calledAfterPhaseFinished_shouldThrow() {
        GameState gameState = initBasicGame();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        // fase finita → non puoi più piazzare
        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(t1, 3)
        );
    }

    @Test
    void setPosition_samePlayerTwice_shouldFail() {
        GameState gameState = initBasicGame();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(t1, 4)
        );
    }

    @Test
    void chooseCard_noPlayersAvailable_shouldThrow() {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        // svuota turno iniziale
        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        // forza situazione senza order valida
        gameState.getBiddingTrail().getTotemsOrder().clear();

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), t1)
        );
    }

    @Test
    void setPosition_emptyPlayerOrder_shouldThrow() {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(t1, 3)
        );
    }
    @Test
    void setPosition_wrongTurn_shouldThrowGameException() {
        GameState gameState = initGameState();

        Totem wrong = gameState.getPlayers().get(1).getTotem();

        assertThrows(GameException.class, () ->
                gameState.notifySetPosition(wrong, 1)
        );
    }

    @Test
    void endRound_shouldAdvanceRoundWithoutErrors() {
        GameState gameState = initGameState();

        assertDoesNotThrow(gameState::notifyEndRound);
    }

    @Test
    void getCurrentRound_shouldReturnNonNull() {
        GameState gameState = initGameState();

        Integer round = gameState.getCurrentRound();

        assertNotNull(round);
    }

    @Test
    void getCurrentRound_afterEndRound_shouldChangeOrRemainValid() {
        GameState gameState = initGameState();

        Integer before = gameState.getCurrentRound();

        gameState.notifyEndRound();

        Integer after = gameState.getCurrentRound();

        assertNotNull(after);
    }

    @Test
    void eventApplication_shouldNotThrow() {
        GameState gameState = initGameState();

        assertDoesNotThrow(gameState::notifyEventApplication);
    }

    @Test
    void endGame_shouldNotThrow() {
        GameState gameState = initGameState();

        assertDoesNotThrow(gameState::notifyEndGame);
    }

    @Test
    void disconnect_shouldRemovePlayerFromTurnOrder() throws Exception {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        // ✅ devi COMPLETARE la fase di positioning
        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        // ora biddingTrail è valido
        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);

        gameState.notifyDisconnectedPlayer(first);

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), first)
        );
    }

    @Test
    void reconnection_shouldAllowPlayAgain() throws Exception {
        GameState gameState = initGameState();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        gameState.notifyDisconnectedPlayer(first);
        gameState.notifyReconnection(first);

        // prima gioca second
        gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), second);

        // poi first
        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), first)
        );
    }

    @Test
    void reconnection_shouldNotDuplicatePlayer() {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();

        gameState.notifyDisconnectedPlayer(t1);
        gameState.notifyReconnection(t1);
        gameState.notifyReconnection(t1);

        long count = gameState.getBiddingTrail()
                .getTotemsOrder()
                .stream()
                .filter(t -> t.equals(t1))
                .count();

        assertTrue(count <= 1);
    }

    @Test
    void event_then_endRound_then_chooseCard_shouldNotBreakFlow() {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertDoesNotThrow(() -> {
            gameState.notifyEventApplication();
            gameState.notifyEndRound();

            gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), t1);
        });
    }

    @Test
    void fullGameFlow_shouldNotCrash() {
        GameState gameState = initGameState();

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        // setup
        gameState.notifySetPosition(t1, 1);
        gameState.notifySetPosition(t2, 2);

        assertDoesNotThrow(() -> {
            gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), t1);
            gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), t2);

            gameState.notifyEventApplication();
            gameState.notifyEndRound();

            gameState.notifyEndGame();
        });
    }

    @Test
    void gameState_shouldForwardOnDrawBuildingToPlayerTurnObserver() throws Exception {
        GameState gameState = new GameState(new FakeVirtualView());

        FakePlayerTurnObserver fakeObserver = new FakePlayerTurnObserver();
        injectObserver(gameState, fakeObserver);

        BuildingOnDrawEffect building = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        gameState.addBuildingAsListener(building);

        assertEquals(1, fakeObserver.drawRegistrations);
    }

    private static class FakeEventBuilding extends BuildingOnEventEffect {

        boolean called = false;

        public FakeEventBuilding() {
            super(1,
                    new PrestigePoint(0),
                    BuildingEffectName.HUNTING_EVENT,
                    new FoodPoint(0),
                    CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2);
        }

        @Override
        public void addAsEffectListener(IBuildingOnEventVisitor observer) {
            called = true;
        }

        @Override
        public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {}
    }

    @Test
    void gameState_shouldForwardEventBuildingCorrectly() {

        GameState gameState = new GameState(new FakeVirtualView());

        FakeEventBuilding building = new FakeEventBuilding();

        gameState.addBuildingAsListener(building);

        assertTrue(building.called,
                "La building Event non è stata smistata correttamente");
    }

    @Test
    void gameState_shouldRouteAllBuildingTypesCorrectly() throws Exception {

        GameState gameState = new GameState(new FakeVirtualView());

        // ===== ON DRAW =====
        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        BuildingOnDrawEffect onDraw = new BuildingOnDrawEffect(
                1,
                new PrestigePoint(0),
                BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                new FoodPoint(0),
                CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
        );

        gameState.addBuildingAsListener(onDraw);

        assertEquals(1, fake.drawRegistrations);

        // ===== EVENT =====
        FakeEventBuilding eventBuilding = new FakeEventBuilding();

        gameState.addBuildingAsListener(eventBuilding);

        assertTrue(eventBuilding.called);

        // ===== END GAME =====
        BuildingOnEndGameEffect endGame = new BuildingOnEndGameEffect(
                3,
                new PrestigePoint(0),
                BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                new FoodPoint(0),
                CardId.BUILDING_E3_PRESTIGE_ENDGAME_COST_10
        );

        assertDoesNotThrow(() ->
                gameState.addBuildingAsListener(endGame)
        );
    }
}
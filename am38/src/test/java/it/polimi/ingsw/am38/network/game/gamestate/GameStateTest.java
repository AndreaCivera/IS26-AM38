package it.polimi.ingsw.am38.network.game.gamestate;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.characters.Inventor;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.utilities.Invention;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameStateTest {

    // =========================
    // ✅ FAKE VIEW
    // =========================
    private static class FakeVirtualView implements IVirtualView {
        @Override public void updateStartGame(GameStateDTO dto) {}
        @Override public void updateSetPosition(TotemDTO t, Integer p) {}
        @Override public void updateRoundEnded(GameStateDTO dto, Integer r) {}
        @Override public void updateEndGame(ScoringResultsDTO dto) {}
        @Override public void updateChooseCard(TotemDTO t, List<CardDTO> c) {}
        @Override public void updateGameException(GameException e) {}
        @Override public void updatePlayerDisconnected(TotemDTO t) {}
        @Override public void updatePlayerReconnected(TotemDTO t) {}
        @Override public void updateEventApllied(List<EventEffect> e, CardDTO c) {}
    }

    // =========================
    // ✅ FAKE BOARD
    // =========================
    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
        }
    }

    // =========================
    // ✅ FAKE OBSERVER (mock-safe)
    // =========================
    private static class FakePlayerTurnObserver extends PlayerTurnObserver {

        boolean playerTurnCalled = false;
        boolean extraTurnCalled = false;

        public FakePlayerTurnObserver() {
            super(null);
        }

        @Override
        public void applyPlayerTurn(List<Characters> selectedCharacters,
                                    List<Building> selectedBuildings,
                                    Totem totem) {
            playerTurnCalled = true;
        }

        @Override
        public void applyExtraCardTurn(List<Characters> selectedCharacters,
                                       List<Building> selectedBuildings,
                                       Totem totem) {
            extraTurnCalled = true;
        }
    }

    // =========================
    // ✅ INIT GAME
    // =========================
    private GameState initGame() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        totems.add(new Totem("P1", ColorType.BLACK));
        totems.add(new Totem("P2", ColorType.WHITE));

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        FakeCardOnBoard fakeBoard = new FakeCardOnBoard();
        fakeBoard.init(config); // ✅ ESSENZIALE

        gameState.setCardOnBoard(fakeBoard);

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 2);
        gameState.notifySetPosition(t2, 1);

        return gameState;
    }

    // =========================
    // ✅ INJECT OBSERVER
    // =========================
    private void injectObserver(GameState gameState, PlayerTurnObserver observer) throws Exception {
        Field f = GameState.class.getDeclaredField("playerTurnEnabler");
        f.setAccessible(true);
        f.set(gameState, observer);
    }

    // =========================
    // ✅ TURNO CORRETTO
    // =========================
    @Test
    void chooseCard_validTurn_callsPlayerTurn() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        Totem current = gameState.getBiddingTrail().getTotemsOrder().get(0);

        List<Characters> chars = new ArrayList<>();
        chars.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        gameState.notifyChooseCard(chars, new ArrayList<>(), current);

        assertTrue(fake.playerTurnCalled);
    }

    // =========================
    // ❌ TURNO SBAGLIATO
    // =========================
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

        assertFalse(fake.playerTurnCalled);
    }

    // =========================
    // ✅ AVANZAMENTO TURNO
    // =========================
    @Test
    void chooseCard_shouldAdvanceTurn() throws Exception {
        GameState gameState = initGame();

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        List<Totem> order = new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        List<Characters> c1 = new ArrayList<>();
        c1.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        gameState.notifyChooseCard(c1, new ArrayList<>(), first);

        List<Characters> c2 = new ArrayList<>();
        c2.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        gameState.notifyChooseCard(c2, new ArrayList<>(), second);

        assertTrue(fake.playerTurnCalled);
    }

    // =========================
    // ✅ EXTRA CARD OK
    // =========================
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

        // ✅ P1
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first);

        // ✅ P2
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                second);

        // ✅ EXTRA P1
        gameState.notifyChooseCard(
                List.of(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION)),
                new ArrayList<>(),
                first);

        assertTrue(fake.extraTurnCalled);
    }

    // =========================
    // ❌ EXTRA CARD INVALIDA
    // =========================
    @Test
    void chooseCard_extraCard_invalid_shouldThrow() throws Exception {
        GameState gameState = initGame();

        PlayerHand player = gameState.getPlayers().get(0);
        player.getModifierTable().put(ModifierKey.EXTRACARD, true);

        FakePlayerTurnObserver fake = new FakePlayerTurnObserver();
        injectObserver(gameState, fake);

        Totem first = gameState.getBiddingTrail().getTotemsOrder().get(0);

        List<Characters> normal = new ArrayList<>();
        normal.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));
        gameState.notifyChooseCard(normal, new ArrayList<>(), first);

        List<Characters> extraC = new ArrayList<>();
        extraC.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        List<Building> extraB = new ArrayList<>();
        extraB.add(null);

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(extraC, extraB, first)
        );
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
    void reconnection_shouldAddPlayerBack() {
        GameState gameState = initGame();

        Totem player = gameState.getPlayers().get(0).getTotem();

        gameState.notifyDisconnectedPlayer(player);
        gameState.notifyReconnection(player);

        // non dà errori (è tornato nella lista)
        assertDoesNotThrow(() ->
                gameState.notifyReconnection(player)
        );
    }

    @Test
    void endRound_shouldNotThrow() {
        GameState gameState = initGame();

        assertDoesNotThrow(gameState::notifyEndRound
        );
    }


}


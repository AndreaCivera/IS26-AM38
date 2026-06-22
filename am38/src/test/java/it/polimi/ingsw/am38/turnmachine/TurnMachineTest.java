package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachine;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachineState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnMachineTest {

    private static class FakeVirtualView implements IVirtualView {

        boolean exceptionCalled = false;
        boolean startGameCalled = false;
        boolean roundEndedCalled = false;
        boolean disconnectedCalled = false;

        int exceptionCallCount = 0;
        int disconnectedCallCount = 0;

        TotemDTO lastDisconnectedTotem;
        GamePhase lastDisconnectedPhase;

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
            startGameCalled = true;
        }

        @Override
        public void updateSetPosition(TotemDTO t, Integer p) {}

        @Override
        public void updateRoundEnded(GameStateEndRoundDTO dto, Integer r) {
            roundEndedCalled = true;
        }

        @Override
        public void updateEndGame(ScoringResultsDTO dto) {}

        @Override
        public void updateChooseCard(
                TotemDTO t,
                List<CardDTO> c,
                Integer newFoodPoint,
                Integer newPrestigePoint
        ) {}

        @Override
        public void updateGameException(GameException e) {
            exceptionCalled = true;
            exceptionCallCount++;
        }

        @Override
        public void updatePlayerDisconnected(TotemDTO t, GamePhase gamePhase) {
            disconnectedCalled = true;
            disconnectedCallCount++;
            lastDisconnectedTotem = t;
            lastDisconnectedPhase = gamePhase;
        }

        @Override
        public void updateEventApplied(List<EventEffect> e, CardDTO c) {}

        @Override
        public void updateNewPlayerOrder(List<PlayerTurnDTO> playerTurnDTOList) {}

        @Override
        public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {}
    }

    /**
     * GameState controllabile usato per isolare la logica di TurnMachine.
     */
    private static class FakeGameState extends GameState {

        boolean disconnectedCalled = false;
        boolean remainingPlayers = true;

        Totem lastDisconnectedTotem;
        GamePhase lastDisconnectedPhase;

        FakeGameState(IVirtualView view) {
            super(view);
        }

        @Override
        public void notifyDisconnectedPlayer(Totem totem, GamePhase gamePhase) {
            disconnectedCalled = true;
            lastDisconnectedTotem = totem;
            lastDisconnectedPhase = gamePhase;
        }

        @Override
        public Boolean validRemainingPlayer() {
            return remainingPlayers;
        }
    }

    /**
     * Holder per restituire TurnMachine + i Totem reali del config.
     * Nei test bisogna usare questi Totem, non crearne di nuovi.
     */
    private static class SetupData {
        final TurnMachine tm;
        final Totem p1;
        final Totem p2;

        SetupData(TurnMachine tm, Totem p1, Totem p2) {
            this.tm = tm;
            this.p1 = p1;
            this.p2 = p2;
        }
    }

    private SetupData initTM(FakeVirtualView view) {
        TurnMachine tm = new TurnMachine(view);

        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);

        GameConfiguration config = new GameConfiguration(
                2,
                BigInteger.ONE,
                "game",
                List.of(p1, p2)
        );

        tm.startGame(config);

        return new SetupData(tm, p1, p2);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            fail("Unable to set private field '" + fieldName + "'", e);
        }
    }

    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            return fail("Unable to read private field '" + fieldName + "'", e);
        }
    }

    @Test
    void constructor_shouldStartWithoutGameStateAndPendingTotems() {
        TurnMachine tm = new TurnMachine(new FakeVirtualView());

        assertAll(
                () -> assertNull(tm.getGameState()),
                () -> assertNotNull(tm.getPendingTotems()),
                () -> assertTrue(tm.getPendingTotems().isEmpty()),
                () -> assertEquals(TurnMachineState.IDLE, getPrivateField(tm, "state"))
        );
    }

    @Test
    void startGame_shouldInitializeGameState_andNotifyView() {
        FakeVirtualView view = new FakeVirtualView();

        SetupData setup = initTM(view);

        assertAll(
                () -> assertNotNull(setup.tm.getGameState()),
                () -> assertTrue(view.startGameCalled)
        );
    }

    @Test
    void startGame_calledAgain_shouldReplacePreviousGameState() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        GameState firstGameState = setup.tm.getGameState();

        Totem p3 = new Totem("P3", ColorType.YELLOW);
        Totem p4 = new Totem("P4", ColorType.BLACK);
        GameConfiguration secondConfig = new GameConfiguration(
                2,
                BigInteger.TWO,
                "second-game",
                List.of(p3, p4)
        );

        setup.tm.startGame(secondConfig);

        assertAll(
                () -> assertNotNull(setup.tm.getGameState()),
                () -> assertNotSame(firstGameState, setup.tm.getGameState()),
                () -> assertEquals("second-game", setup.tm.getGameState().getGameName())
        );
    }

    @Test
    void setPosition_validFlow_shouldAdvanceState() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() -> setup.tm.setPosition(setup.p1, 1));
        assertDoesNotThrow(() -> setup.tm.setPosition(setup.p2, 2));

        assertDoesNotThrow(() ->
                setup.tm.chooseCard(new ArrayList<>(), new ArrayList<>(), setup.p1)
        );
    }

    @Test
    void setPosition_invalidState_shouldTriggerExceptionView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        tm.setPosition(new Totem("P1", ColorType.BLACK), 1);

        assertAll(
                () -> assertTrue(view.exceptionCalled),
                () -> assertEquals(1, view.exceptionCallCount)
        );
    }

    @Test
    void chooseCard_invalidState_shouldTriggerExceptionView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        tm.chooseCard(
                new ArrayList<>(),
                new ArrayList<>(),
                new Totem("P1", ColorType.BLACK)
        );

        assertAll(
                () -> assertTrue(view.exceptionCalled),
                () -> assertEquals(1, view.exceptionCallCount)
        );
    }

    @Test
    void playerDisconnected_beforeStartGame_shouldBeIgnored() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        assertDoesNotThrow(() ->
                tm.playerDisconnected(new Totem("P1", ColorType.BLACK))
        );

        assertFalse(view.disconnectedCalled);
    }

    @Test
    void playerDisconnected_withNullTotem_shouldBeIgnored() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() -> setup.tm.playerDisconnected(null));

        assertFalse(view.disconnectedCalled);
    }

    @Test
    void playerDisconnected_inUnsupportedState_shouldBeIgnored() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        setPrivateField(setup.tm, "state", TurnMachineState.IDLE);

        assertDoesNotThrow(() ->
                setup.tm.playerDisconnected(setup.p1)
        );

        assertFalse(view.disconnectedCalled);
    }

    @Test
    void playerDisconnected_inChooseAction_shouldUsePositionPhase() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);
        FakeGameState fakeGameState = new FakeGameState(view);

        setPrivateField(tm, "gameState", fakeGameState);
        setPrivateField(tm, "state", TurnMachineState.CHOOSE_ACTION);

        Totem player = new Totem("P1", ColorType.BLACK);
        tm.playerDisconnected(player);

        assertAll(
                () -> assertTrue(fakeGameState.disconnectedCalled),
                () -> assertEquals(player, fakeGameState.lastDisconnectedTotem),
                () -> assertEquals(GamePhase.POSITION, fakeGameState.lastDisconnectedPhase)
        );
    }

    @Test
    void playerDisconnected_inPlayerTurn_shouldUseChooseCardPhase() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);
        FakeGameState fakeGameState = new FakeGameState(view);

        setPrivateField(tm, "gameState", fakeGameState);
        setPrivateField(tm, "state", TurnMachineState.PLAYER_TURN);

        Totem player = new Totem("P1", ColorType.BLACK);
        tm.playerDisconnected(player);

        assertAll(
                () -> assertTrue(fakeGameState.disconnectedCalled),
                () -> assertEquals(player, fakeGameState.lastDisconnectedTotem),
                () -> assertEquals(GamePhase.CHOOSE_CARD, fakeGameState.lastDisconnectedPhase)
        );
    }

    @Test
    void playerDisconnected_whenPlayersRemain_shouldNotAdvanceState() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);
        FakeGameState fakeGameState = new FakeGameState(view);
        fakeGameState.remainingPlayers = true;

        setPrivateField(tm, "gameState", fakeGameState);
        setPrivateField(tm, "state", TurnMachineState.CHOOSE_ACTION);

        tm.playerDisconnected(new Totem("P1", ColorType.BLACK));

        assertEquals(TurnMachineState.CHOOSE_ACTION, getPrivateField(tm, "state"));
    }

    @Test
    void playerDisconnected_whenNoPlayersRemain_shouldAdvanceState() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);
        FakeGameState fakeGameState = new FakeGameState(view);
        fakeGameState.remainingPlayers = false;

        setPrivateField(tm, "gameState", fakeGameState);
        setPrivateField(tm, "state", TurnMachineState.CHOOSE_ACTION);

        tm.playerDisconnected(new Totem("P1", ColorType.BLACK));

        assertEquals(TurnMachineState.PLAYER_TURN, getPrivateField(tm, "state"));
    }

    @Test
    void playerReconnected_beforeStartGame_shouldBeIgnored() {
        TurnMachine tm = new TurnMachine(new FakeVirtualView());
        Totem player = new Totem("P1", ColorType.BLACK);

        tm.playerReconnected(player);

        assertTrue(tm.getPendingTotems().isEmpty());
    }

    @Test
    void playerReconnected_withNullTotem_shouldBeIgnored() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        setup.tm.playerReconnected(null);

        assertTrue(setup.tm.getPendingTotems().isEmpty());
    }

    @Test
    void playerReconnected_shouldAddTotemToPendingList() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        setup.tm.playerReconnected(setup.p1);

        assertAll(
                () -> assertEquals(1, setup.tm.getPendingTotems().size()),
                () -> assertTrue(setup.tm.getPendingTotems().contains(setup.p1))
        );
    }

    @Test
    void multipleReconnectionsOfSamePlayer_shouldNotCreateDuplicates() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        setup.tm.playerReconnected(setup.p1);
        setup.tm.playerReconnected(setup.p1);
        setup.tm.playerReconnected(setup.p1);

        assertEquals(List.of(setup.p1), setup.tm.getPendingTotems());
    }

    @Test
    void reconnectionsOfDifferentPlayers_shouldAddBothPlayers() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        setup.tm.playerReconnected(setup.p1);
        setup.tm.playerReconnected(setup.p2);

        assertAll(
                () -> assertEquals(2, setup.tm.getPendingTotems().size()),
                () -> assertTrue(setup.tm.getPendingTotems().containsAll(List.of(setup.p1, setup.p2)))
        );
    }

    @Test
    void getPendingTotems_shouldReturnLivePendingList() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        List<Totem> pending = setup.tm.getPendingTotems();
        pending.add(setup.p1);

        assertTrue(setup.tm.getPendingTotems().contains(setup.p1));
    }

    @Test
    void nextRound_transition_shouldCallEndRound() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() ->
                setup.tm.setState(TurnMachineState.NEXT_ROUND)
        );

        assertTrue(view.roundEndedCalled);
    }

    @Test
    void gettersAndReferenceBehavior() {
        Totem t1 = new Totem("Alice", ColorType.YELLOW, BigInteger.ONE);
        Totem t2 = new Totem("Bob", ColorType.BLACK, BigInteger.TEN);
        List<Totem> totems = new ArrayList<>(List.of(t1, t2));
        GameConfiguration cfg = new GameConfiguration(2, BigInteger.valueOf(42), "MyGame", totems);
        assertEquals(2, cfg.getNumOfPlayer());
        assertEquals(BigInteger.valueOf(42), cfg.getGameId());
        assertEquals("MyGame", cfg.getGameName());
        assertSame(totems, cfg.getTotems());
        totems.remove(t1);
        assertEquals(1, cfg.getTotems().size());
    }

    @Test    void nullsAreAccepted() {
        GameConfiguration cfg = new GameConfiguration(null, null, null, null);
        assertNull(cfg.getNumOfPlayer());
        assertNull(cfg.getGameId());
        assertNull(cfg.getGameName());
        assertNull(cfg.getTotems());
    }
}

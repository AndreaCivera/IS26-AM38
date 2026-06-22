package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.ITurnMachineNextStateSetter;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachineState;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnMachineStateTest {

    // =========================
    //  FAKE GAMESTATE
    // =========================
    private static class FakeGameState extends GameState {
        int reconnectionCount = 0;

        boolean startCalled = false;
        boolean setPositionCalled = false;
        boolean chooseCardCalled = false;
        boolean eventCalled = false;
        boolean endRoundCalled = false;
        boolean endGameCalled = false;
        boolean newOrderCalled = false;

        final List<Totem> reconnectedTotems = new ArrayList<>();

        boolean remainingPlayers = false;
        int round = 1;

        public FakeGameState() {
            super(null);
        }

        @Override
        public void notifyReconnection(Totem totem) {
            reconnectionCount++;
            reconnectedTotems.add(totem);
        }

        @Override
        public void notifyStartGame(GameConfiguration config) {
            startCalled = true;
        }

        @Override
        public void notifySetPosition(Totem t, Integer p) {
            setPositionCalled = true;
        }

        @Override
        public void notifyChooseCard(List<Characters> c, List<Building> b, Totem t) {
            chooseCardCalled = true;
        }

        @Override
        public void notifyEventApplication() {
            eventCalled = true;
        }

        @Override
        public void notifyEndRound() {
            endRoundCalled = true;
        }

        @Override
        public void notifyEndGame() {
            endGameCalled = true;
        }

        @Override
        public Boolean validRemainingPlayer() {
            return remainingPlayers;
        }

        @Override
        public Integer getCurrentRound() {
            return round;
        }

        @Override
        public void notifyNewOrder() {
            newOrderCalled = true;
        }
    }
    // =========================
    //  FAKE CONTEXT
    // =========================
    private static class FakeContext implements ITurnMachineNextStateSetter {

        private TurnMachineState state;
        private final FakeGameState gameState;

        public FakeContext(FakeGameState gameState) {
            this.gameState = gameState;
        }

        @Override
        public void setState(TurnMachineState state) {
            this.state = state;
        }

        @Override
        public GameState getGameState() {
            return gameState;
        }


        private List<Totem> pendingTotems = new ArrayList<>();

        public void setPendingTotems(List<Totem> totems) {
            this.pendingTotems = totems;
        }

        @Override
        public List<Totem> getPendingTotems() {
            return pendingTotems;
        }


        public TurnMachineState getState() {
            return state;
        }
    }

    // =========================
    //  INIT_GAME
    // =========================
    @Test
    void initGame_shouldCallGameState_andMoveToChooseAction() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.INIT_GAME.startGame(ctx, null);

        assertTrue(gs.startCalled);
        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());
    }

    // =========================
    //  CHOOSE_ACTION → PLAYER_TURN
    // =========================
    @Test
    void chooseAction_shouldCallSetPosition_andStay_ifPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = true;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.CHOOSE_ACTION.setPosition(ctx,
                new Totem("P1", ColorType.BLACK), 1);

        assertTrue(gs.setPositionCalled);
        assertNull(ctx.getState());
    }

    @Test
    void chooseAction_shouldMoveToPlayerTurn_whenNoPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = false;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.CHOOSE_ACTION.setPosition(ctx,
                new Totem("P1", ColorType.BLACK), 1);

        assertAll(
                () -> assertTrue(gs.setPositionCalled),
                () -> assertTrue(gs.newOrderCalled),
                () -> assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState())
        );
    }

    // =========================
    //  PLAYER_TURN → EVENT_APPLICATION
    // =========================
    @Test
    void playerTurn_shouldCallChooseCard_andStay_ifPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = true;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.PLAYER_TURN.chooseCard(ctx,
                new ArrayList<>(), new ArrayList<>(),
                new Totem("P1", ColorType.BLACK));

        assertTrue(gs.chooseCardCalled);
        assertNull(ctx.getState());
    }

    @Test
    void playerTurn_shouldMoveToEventApplication_whenNoPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = false;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.PLAYER_TURN.chooseCard(ctx,
                new ArrayList<>(), new ArrayList<>(),
                new Totem("P1", ColorType.BLACK));

        assertEquals(TurnMachineState.EVENT_APPLICATION, ctx.getState());
    }

    // =========================
    //  EVENT_APPLICATION
    // =========================
    @Test
    void eventApplication_shouldTriggerEvent_andGoNextRound() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.EVENT_APPLICATION.transitionToNextState(ctx);

        assertTrue(gs.eventCalled);
        assertEquals(TurnMachineState.NEXT_ROUND, ctx.getState());
    }

    // =========================
    //  NEXT_ROUND
    // =========================
    @Test
    void nextRound_shouldGoToChooseAction_ifNotLastRound() {
        FakeGameState gs = new FakeGameState();
        gs.round = 3;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertTrue(gs.endRoundCalled);
        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());
    }

    @Test
    void nextRound_shouldGoToEndGame_ifRound10() {
        FakeGameState gs = new FakeGameState();
        gs.round = 10;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertEquals(TurnMachineState.END_GAME, ctx.getState());
    }

    // =========================
    //  END_GAME
    // =========================
    @Test
    void endGame_shouldCallEndGame_andGoIdle() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.END_GAME.transitionToNextState(ctx);

        assertTrue(gs.endGameCalled);
        assertEquals(TurnMachineState.IDLE, ctx.getState());
    }

    // =========================
    //  IDLE
    // =========================
    @Test
    void idle_shouldStayIdle() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.IDLE.transitionToNextState(ctx);

        assertEquals(TurnMachineState.IDLE, ctx.getState());
    }

    @Test
    void fullStateMachineFlow_shouldTraverseAllStates() {

        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);

        // =========================
        // INIT_GAME → CHOOSE_ACTION
        // =========================
        TurnMachineState.INIT_GAME.startGame(ctx, null);

        assertTrue(gs.startCalled);
        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());

        // =========================
        // CHOOSE_ACTION
        // =========================

        gs.remainingPlayers = true;
        TurnMachineState.CHOOSE_ACTION.setPosition(ctx, p1, 1);

        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());

        gs.remainingPlayers = false;
        TurnMachineState.CHOOSE_ACTION.setPosition(ctx, p2, 2);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());

        // =========================
        // PLAYER_TURN
        // =========================

        gs.remainingPlayers = true;
        TurnMachineState.PLAYER_TURN.chooseCard(ctx,
                new ArrayList<>(), new ArrayList<>(), p1);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());

        gs.remainingPlayers = false;
        TurnMachineState.PLAYER_TURN.chooseCard(ctx,
                new ArrayList<>(), new ArrayList<>(), p2);

        assertEquals(TurnMachineState.EVENT_APPLICATION, ctx.getState());

        // =========================
        // EVENT_APPLICATION
        // =========================
        TurnMachineState.EVENT_APPLICATION.transitionToNextState(ctx);

        assertTrue(gs.eventCalled);
        assertEquals(TurnMachineState.NEXT_ROUND, ctx.getState());

        // =========================
        // NEXT_ROUND normale
        // =========================
        gs.round = 3;
        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertTrue(gs.endRoundCalled);
        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());

        // =========================
        // NEXT_ROUND → END_GAME
        // =========================
        gs.round = 10;
        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertEquals(TurnMachineState.END_GAME, ctx.getState());

        // =========================
        // END_GAME → IDLE
        // =========================
        TurnMachineState.END_GAME.transitionToNextState(ctx);

        assertTrue(gs.endGameCalled);
        assertEquals(TurnMachineState.IDLE, ctx.getState());
    }


    // =========================
    //  IS AUTOMATIC
    // =========================
    @Test
    void isAutomatic_shouldReturnExpectedValueForEveryState() {
        assertAll(
                () -> assertFalse(TurnMachineState.INIT_GAME.isAutomatic()),
                () -> assertFalse(TurnMachineState.CHOOSE_ACTION.isAutomatic()),
                () -> assertFalse(TurnMachineState.PLAYER_TURN.isAutomatic()),
                () -> assertTrue(TurnMachineState.EVENT_APPLICATION.isAutomatic()),
                () -> assertTrue(TurnMachineState.NEXT_ROUND.isAutomatic()),
                () -> assertTrue(TurnMachineState.END_GAME.isAutomatic()),
                () -> assertFalse(TurnMachineState.IDLE.isAutomatic())
        );
    }

    // =========================
    //  TRANSIZIONI DIRETTE
    // =========================
    @Test
    void initGame_transitionToNextState_shouldMoveToChooseAction() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.INIT_GAME.transitionToNextState(ctx);

        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());
    }

    @Test
    void chooseAction_transitionToNextState_shouldMoveToPlayerTurn() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.CHOOSE_ACTION.transitionToNextState(ctx);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());
    }

    @Test
    void playerTurn_transitionToNextState_shouldMoveToEventApplication() {
        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.PLAYER_TURN.transitionToNextState(ctx);

        assertEquals(TurnMachineState.EVENT_APPLICATION, ctx.getState());
    }

    // =========================
    //  NEXT_ROUND + RECONNECTIONS
    // =========================
    @Test
    void nextRound_withPendingTotems_shouldNotifyEveryReconnectionAndClearList() {
        FakeGameState gs = new FakeGameState();
        gs.round = 4;

        FakeContext ctx = new FakeContext(gs);

        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);

        List<Totem> pending = new ArrayList<>(List.of(p1, p2));
        ctx.setPendingTotems(pending);

        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertAll(
                () -> assertEquals(2, gs.reconnectionCount),
                () -> assertEquals(List.of(p1, p2), gs.reconnectedTotems),
                () -> assertTrue(ctx.getPendingTotems().isEmpty()),
                () -> assertTrue(gs.endRoundCalled),
                () -> assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState())
        );
    }

    @Test
    void nextRound_withoutPendingTotems_shouldNotNotifyReconnection() {
        FakeGameState gs = new FakeGameState();
        gs.round = 4;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertAll(
                () -> assertEquals(0, gs.reconnectionCount),
                () -> assertTrue(gs.reconnectedTotems.isEmpty()),
                () -> assertTrue(ctx.getPendingTotems().isEmpty()),
                () -> assertTrue(gs.endRoundCalled),
                () -> assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState())
        );
    }

    @Test
    void nextRound_atRoundTen_shouldProcessReconnectionsBeforeEndGameTransition() {
        FakeGameState gs = new FakeGameState();
        gs.round = 10;

        FakeContext ctx = new FakeContext(gs);

        Totem player = new Totem("P1", ColorType.BLACK);
        ctx.setPendingTotems(new ArrayList<>(List.of(player)));

        TurnMachineState.NEXT_ROUND.transitionToNextState(ctx);

        assertAll(
                () -> assertEquals(1, gs.reconnectionCount),
                () -> assertEquals(List.of(player), gs.reconnectedTotems),
                () -> assertTrue(ctx.getPendingTotems().isEmpty()),
                () -> assertTrue(gs.endRoundCalled),
                () -> assertEquals(TurnMachineState.END_GAME, ctx.getState())
        );
    }

}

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
    // ✅ FAKE GAMESTATE
    // =========================
    private static class FakeGameState extends GameState {
        int reconnectionCount = 0;

        boolean startCalled = false;
        boolean setPositionCalled = false;
        boolean chooseCardCalled = false;
        boolean eventCalled = false;
        boolean endRoundCalled = false;
        boolean endGameCalled = false;

        boolean remainingPlayers = false;
        int round = 1;

        public FakeGameState() {
            super(null);
        }

        @Override
        public void notifyReconnection(Totem totem) {
            reconnectionCount++; // ✅ QUESTO MANCAVA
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
    }
    // =========================
    // ✅ FAKE CONTEXT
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
    // ✅ INIT_GAME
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
    // ✅ CHOOSE_ACTION → PLAYER_TURN
    // =========================
    @Test
    void chooseAction_shouldCallSetPosition_andStay_ifPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = true;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.CHOOSE_ACTION.setPosition(ctx,
                new Totem("P1", ColorType.BLACK), 1);

        assertTrue(gs.setPositionCalled);
        assertNull(ctx.getState()); // non cambia stato
    }

    @Test
    void chooseAction_shouldMoveToPlayerTurn_whenNoPlayersRemain() {
        FakeGameState gs = new FakeGameState();
        gs.remainingPlayers = false;

        FakeContext ctx = new FakeContext(gs);

        TurnMachineState.CHOOSE_ACTION.setPosition(ctx,
                new Totem("P1", ColorType.BLACK), 1);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());
    }

    // =========================
    // ✅ PLAYER_TURN → EVENT_APPLICATION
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
    // ✅ EVENT_APPLICATION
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
    // ✅ NEXT_ROUND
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
    // ✅ END_GAME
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
    // ✅ IDLE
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

        // primo player → NON cambia stato
        gs.remainingPlayers = true;
        TurnMachineState.CHOOSE_ACTION.setPosition(ctx, p1, 1);

        // ✅ NON usa null → deve restare lo stesso stato
        assertEquals(TurnMachineState.CHOOSE_ACTION, ctx.getState());

        // secondo player → cambia stato
        gs.remainingPlayers = false;
        TurnMachineState.CHOOSE_ACTION.setPosition(ctx, p2, 2);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());

        // =========================
        // PLAYER_TURN
        // =========================

        // primo → NON cambia
        gs.remainingPlayers = true;
        TurnMachineState.PLAYER_TURN.chooseCard(ctx,
                new ArrayList<>(), new ArrayList<>(), p1);

        assertEquals(TurnMachineState.PLAYER_TURN, ctx.getState());

        // secondo → cambia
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

    @Test
    void reconnectPlayers_shouldCallGameState_andClearList() {

        FakeGameState gs = new FakeGameState();
        FakeContext ctx = new FakeContext(gs);

        List<Totem> players = new ArrayList<>();
        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);

        players.add(p1);
        players.add(p2);



        ctx.setPendingTotems(players); // 👈 serve setter nel fake

        gs.reconnectionCount = 0;
        gs.remainingPlayers = true;

        TurnMachineState.CHOOSE_ACTION.setPosition(ctx, p1, 1);

        // ✅ verifica chiamate
        assertEquals(2, gs.reconnectionCount);

        // ✅ verifica lista svuotata
        assertTrue(players.isEmpty());
    }
}
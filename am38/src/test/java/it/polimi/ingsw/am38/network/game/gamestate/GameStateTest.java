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
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.utilities.Invention;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameStateTest {

    // ✅ Fake VirtualView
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

    private static class FakeCardOnBoard extends CardOnBoard {
        @Override
        public void drawSetOfCard(Action action,
                                  List<Characters> selectedCharacters,
                                  List<Building> selectedBuildings) {
        }
    }

    private GameState initGame() {
        GameState gameState = new GameState(new FakeVirtualView());

        List<Totem> totems = new ArrayList<>();
        totems.add(new Totem("P1", ColorType.BLACK));
        totems.add(new Totem("P2", ColorType.WHITE));

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        gameState.notifyStartGame(config);

        gameState.setCardOnBoard(new FakeCardOnBoard());

        Totem t1 = gameState.getPlayers().get(0).getTotem();
        Totem t2 = gameState.getPlayers().get(1).getTotem();

        gameState.notifySetPosition(t1, 2);
        gameState.notifySetPosition(t2, 1);

        return gameState;
    }

    @Test
    void notifyChooseCard_validTurn_shouldWork() {
        GameState gameState = initGame();

        Totem current = gameState.getBiddingTrail()
                .getTotemsOrder()
                .get(0);

        List<Characters> characters = new ArrayList<>();
        characters.add(new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        ));

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(characters, new ArrayList<>(), current)
        );
    }

    // =========================
    // ✅ TURNO SBAGLIATO
    // =========================
    @Test
    void notifyChooseCard_wrongTurn_shouldThrow() {
        GameState gameState = initGame();

        List<Totem> order = gameState.getBiddingTrail().getTotemsOrder();

        Totem wrong = order.get(1); // non è il primo

        List<Characters> characters = new ArrayList<>();
        characters.add(new Inventor(
                1,
                Invention.NAVIGATION,
                CardId.INVENTOR_E1_NAVIGATION
        ));

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(characters, new ArrayList<>(), wrong)
        );
    }

    @Test
    void notifyChooseCard_shouldAdvanceTurn() {
        GameState gameState = initGame();

        List<Totem> order =
                new ArrayList<>(gameState.getBiddingTrail().getTotemsOrder());

        Totem first = order.get(0);
        Totem second = order.get(1);

        List<Characters> chars1 = new ArrayList<>();
        chars1.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        gameState.notifyChooseCard(chars1, new ArrayList<>(), first);

        List<Characters> chars2 = new ArrayList<>();
        chars2.add(new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(chars2, new ArrayList<>(), second)
        );
    }
}
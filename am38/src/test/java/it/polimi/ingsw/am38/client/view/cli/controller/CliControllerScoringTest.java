package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.input.commands.DBScoringCommand;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CliControllerScoringTest {

    private ClientSessionContext sessionContext;
    private CliContext cliContext;
    private FakeConnectionToServer connection;
    private CliController controller;

    @BeforeEach
    void setUp() {
        sessionContext = new ClientSessionContext();
        cliContext = new CliContext(CliState.MAIN_MENU, sessionContext);
        connection = new FakeConnectionToServer();

        controller = new CliController(
                cliContext,
                connection,
                new CardSelectionResolver(sessionContext),
                new CardPickPermissionResolver(sessionContext)
        );
    }

    @Test
    void scoringInMainMenuSetsWaitingServerAndCallsLeaderboard() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DBScoringCommand(3));

        assertTrue(connection.showLeaderBoardCalled);
        assertEquals(3, connection.requestedNumOfPlayers);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void scoringInGameOverSetsWaitingServerAndCallsLeaderboard() {
        cliContext.setState(CliState.GAME_OVER);

        controller.handleCommand(new DBScoringCommand(4));

        assertTrue(connection.showLeaderBoardCalled);
        assertEquals(4, connection.requestedNumOfPlayers);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void scoringInLobbyDoesNotCallLeaderboard() {
        cliContext.setState(CliState.LOBBY);

        controller.handleCommand(new DBScoringCommand(3));

        assertFalse(connection.showLeaderBoardCalled);
        assertEquals(CliState.LOBBY, cliContext.getState());
    }

    @Test
    void scoringInChoosingPositionDoesNotCallLeaderboard() {
        cliContext.setState(CliState.CHOOSING_POSITION);

        controller.handleCommand(new DBScoringCommand(3));

        assertFalse(connection.showLeaderBoardCalled);
        assertEquals(CliState.CHOOSING_POSITION, cliContext.getState());
    }

    @Test
    void scoringInChoosingCardDoesNotCallLeaderboard() {
        cliContext.setState(CliState.CHOOSING_CARD);

        controller.handleCommand(new DBScoringCommand(3));

        assertFalse(connection.showLeaderBoardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void scoringWithTwoPlayersIsAccepted() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DBScoringCommand(2));

        assertTrue(connection.showLeaderBoardCalled);
        assertEquals(2, connection.requestedNumOfPlayers);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void scoringWithFivePlayersIsAccepted() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DBScoringCommand(5));

        assertTrue(connection.showLeaderBoardCalled);
        assertEquals(5, connection.requestedNumOfPlayers);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void scoringWithTooFewPlayersDoesNotCallLeaderboard() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DBScoringCommand(1));

        assertFalse(connection.showLeaderBoardCalled);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    @Test
    void scoringWithTooManyPlayersDoesNotCallLeaderboard() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DBScoringCommand(6));

        assertFalse(connection.showLeaderBoardCalled);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    private static class FakeConnectionToServer implements IConnectionToServer {

        private boolean showLeaderBoardCalled;
        private Integer requestedNumOfPlayers;

        @Override
        public void showLeaderBoard(Integer numOfPlayer) {
            showLeaderBoardCalled = true;
            requestedNumOfPlayers = numOfPlayer;
        }

        @Override
        public void showGames() {
        }

        @Override
        public void selectLobbyGame(String gameName) {
        }

        @Override
        public void addPlayer(ColorType color, String name) {
        }

        @Override
        public void readyToPlay() {
        }

        @Override
        public void setPosition(Integer position) {
        }

        @Override
        public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
        }

        @Override
        public void ping() {
        }

        @Override
        public void addNewGameLobby(GameParameters gameParameters) {
        }

        @Override
        public void reconnect(Totem totem, String gameId) {
        }

        @Override
        public void showPlayersInLobby() {
        }

        @Override
        public void disconnectFromPlay() {
        }
    }
}
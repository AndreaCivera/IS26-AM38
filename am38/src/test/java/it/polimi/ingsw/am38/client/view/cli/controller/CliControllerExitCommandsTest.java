package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.input.commands.BackMenuCommand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.DisconnectCommand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.QuitCommand;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CliControllerExitCommandsTest {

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
    void disconnectInMainMenuDoesNotCallServer() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new DisconnectCommand());

        assertFalse(connection.disconnectFromPlayCalled);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    @Test
    void disconnectInLobbyDoesNotCallServer() {
        cliContext.setState(CliState.LOBBY);

        controller.handleCommand(new DisconnectCommand());

        assertFalse(connection.disconnectFromPlayCalled);
        assertEquals(CliState.LOBBY, cliContext.getState());
    }

    @Test
    void disconnectInChoosingPositionCallsServer() {
        cliContext.setState(CliState.CHOOSING_POSITION);

        controller.handleCommand(new DisconnectCommand());

        assertTrue(connection.disconnectFromPlayCalled);
        assertEquals(CliState.CHOOSING_POSITION, cliContext.getState());
    }

    @Test
    void disconnectInChoosingCardCallsServer() {
        cliContext.setState(CliState.CHOOSING_CARD);

        controller.handleCommand(new DisconnectCommand());

        assertTrue(connection.disconnectFromPlayCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void quitInMainMenuDoesNotCallServer() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new QuitCommand());

        assertFalse(connection.disconnectFromPlayCalled);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    @Test
    void quitOutsideMainMenuSetsWaitingServerAndDisconnects() {
        cliContext.setState(CliState.CHOOSING_CARD);

        controller.handleCommand(new QuitCommand());

        assertTrue(connection.disconnectFromPlayCalled);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void backToMenuInLobbyDisconnectsAndRefreshesContext() {
        cliContext.setState(CliState.LOBBY);
        cliContext.setGameName("game1");
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setVirtualGameState(new VirtualGameState());

        controller.handleCommand(new BackMenuCommand());

        assertTrue(connection.disconnectFromPlayCalled);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
        assertThrows(IllegalStateException.class, cliContext::getVirtualGameState);
        assertNull(cliContext.getGameName());
        assertNull(cliContext.getTotem());
    }

    @Test
    void backToMenuInStartGameDisconnectsAndRefreshesContext() {
        cliContext.setState(CliState.START_GAME);
        cliContext.setGameName("game1");
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setVirtualGameState(new VirtualGameState());

        controller.handleCommand(new BackMenuCommand());

        assertTrue(connection.disconnectFromPlayCalled);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
        assertThrows(IllegalStateException.class, cliContext::getVirtualGameState);
        assertNull(cliContext.getGameName());
        assertNull(cliContext.getTotem());
    }

    @Test
    void backToMenuInInvalidStateDoesNotDisconnect() {
        cliContext.setState(CliState.CHOOSING_CARD);

        controller.handleCommand(new BackMenuCommand());

        assertFalse(connection.disconnectFromPlayCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void backToMenuInGameOverRequestsLeaderboardAndRefreshesContext() {
        VirtualGameState gameState = new VirtualGameState(
                "game1",
                new ArrayList<>(),
                null,
                null
        );

        cliContext.setState(CliState.GAME_OVER);
        cliContext.setGameName("game1");
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setVirtualGameState(gameState);

        controller.handleCommand(new BackMenuCommand());

        assertTrue(connection.showLeaderBoardCalled);
        assertEquals(0, connection.requestedLeaderboardPlayers);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
        assertThrows(IllegalStateException.class, cliContext::getVirtualGameState);
        assertNull(cliContext.getGameName());
        assertNull(cliContext.getTotem());
    }

    private static class FakeConnectionToServer implements IConnectionToServer {

        private boolean disconnectFromPlayCalled;
        private boolean showLeaderBoardCalled;
        private Integer requestedLeaderboardPlayers;

        @Override
        public void disconnectFromPlay() {
            disconnectFromPlayCalled = true;
        }

        @Override
        public void showLeaderBoard(Integer numOfPlayer) {
            showLeaderBoardCalled = true;
            requestedLeaderboardPlayers = numOfPlayer;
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
    }
}
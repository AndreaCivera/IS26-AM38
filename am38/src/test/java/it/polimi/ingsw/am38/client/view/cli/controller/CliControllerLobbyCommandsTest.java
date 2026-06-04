package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CliControllerLobbyCommandsTest {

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
    void gamesCommandSetsWaitingServerAndCallsShowGames() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new GamesCommand());

        assertTrue(connection.showGamesCalled);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void selectGameCommandSavesGameNameAndCallsServer() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new SelectGameCommand("testGame"));

        assertTrue(connection.selectLobbyGameCalled);
        assertEquals("testGame", connection.selectedGameName);
        assertEquals("testGame", cliContext.getGameName());
    }

    @Test
    void joinCommandInLobbyCallsAddPlayer() {
        cliContext.setState(CliState.LOBBY);

        controller.handleCommand(new JoinCommand("Aurora", ColorType.YELLOW));

        assertTrue(connection.addPlayerCalled);
        assertEquals("Aurora", connection.addedPlayerName);
        assertEquals(ColorType.YELLOW, connection.addedPlayerColor);
    }

    @Test
    void joinCommandOutsideLobbyDoesNotCallAddPlayer() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new JoinCommand("Aurora", ColorType.YELLOW));

        assertFalse(connection.addPlayerCalled);
    }

    @Test
    void readyCommandInLobbySetsWaitingServerAndCallsReadyToPlay() {
        cliContext.setState(CliState.LOBBY);

        controller.handleCommand(new ReadyCommand());

        assertTrue(connection.readyToPlayCalled);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void readyCommandOutsideLobbyDoesNotCallReadyToPlay() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new ReadyCommand());

        assertFalse(connection.readyToPlayCalled);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    @Test
    void showPlayersCommandInLobbyCallsServer() {
        cliContext.setState(CliState.LOBBY);

        controller.handleCommand(new ShowPlayersInLobbyCommand());

        assertTrue(connection.showPlayersInLobbyCalled);
    }

    @Test
    void showPlayersCommandOutsideLobbyDoesNotCallServer() {
        cliContext.setState(CliState.MAIN_MENU);

        controller.handleCommand(new ShowPlayersInLobbyCommand());

        assertFalse(connection.showPlayersInLobbyCalled);
    }

    @Test
    void createGameCommandInMainMenuCallsAddNewGameLobby() {
        cliContext.setState(CliState.MAIN_MENU);
        GameParameters parameters = new GameParameters(3, "testGame");

        controller.handleCommand(new AddNewGameParametersControl(parameters));

        assertTrue(connection.addNewGameLobbyCalled);
        assertEquals(parameters, connection.createdGameParameters);
    }

    @Test
    void createGameCommandOutsideMainMenuDoesNotCallAddNewGameLobby() {
        cliContext.setState(CliState.LOBBY);
        GameParameters parameters = new GameParameters(3, "testGame");

        controller.handleCommand(new AddNewGameParametersControl(parameters));

        assertFalse(connection.addNewGameLobbyCalled);
    }

    private static class FakeConnectionToServer implements IConnectionToServer {

        private boolean showGamesCalled;
        private boolean selectLobbyGameCalled;
        private boolean addPlayerCalled;
        private boolean readyToPlayCalled;
        private boolean addNewGameLobbyCalled;
        private boolean showPlayersInLobbyCalled;

        private String selectedGameName;
        private String addedPlayerName;
        private ColorType addedPlayerColor;
        private GameParameters createdGameParameters;

        @Override
        public void showGames() {
            showGamesCalled = true;
        }

        @Override
        public void selectLobbyGame(String gameName) {
            selectLobbyGameCalled = true;
            selectedGameName = gameName;
        }

        @Override
        public void addPlayer(ColorType color, String name) {
            addPlayerCalled = true;
            addedPlayerColor = color;
            addedPlayerName = name;
        }

        @Override
        public void readyToPlay() {
            readyToPlayCalled = true;
        }

        @Override
        public void addNewGameLobby(GameParameters gameParameters) {
            addNewGameLobbyCalled = true;
            createdGameParameters = gameParameters;
        }

        @Override
        public void showPlayersInLobby() {
            showPlayersInLobbyCalled = true;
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
        public void reconnect(Totem totem, String gameId) {
        }

        @Override
        public void disconnectFromPlay() {
        }

        @Override
        public void showLeaderBoard(Integer numOfPlayer) {
        }
    }
}
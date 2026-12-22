package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.controller.CliController;
import it.polimi.ingsw.am38.client.view.cli.input.commands.AddNewGameParametersControl;
import it.polimi.ingsw.am38.client.view.cli.input.commands.DBScoringCommand;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CliFrontendScoringAndErrorTest {

    private CliContext cliContext;
    private CliController controller;
    private CliFrontend frontend;
    private StubConnection connection;

    @BeforeEach
    void setUp() {
        ClientSessionContext sessionContext = new ClientSessionContext();
        cliContext = new CliContext(CliState.MAIN_MENU, sessionContext);
        CliPrinter printer = new CliPrinter(cliContext);
        CardSelectionResolver selectionResolver = new CardSelectionResolver(sessionContext);
        CardPickPermissionResolver permissionResolver = new CardPickPermissionResolver(sessionContext);
        connection = new StubConnection();

        controller = new CliController(cliContext, connection, selectionResolver, permissionResolver);
        frontend = new CliFrontend(cliContext, printer, permissionResolver);
        frontend.setConnectionToServer(connection);
    }

    @Test
    void scoringErrorRestoresMainMenuAndAllowsSubsequentCreateCommand() {
        controller.handleCommand(new DBScoringCommand(2));
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());

        frontend.onConnectionError(ConnectionErrorType.DB_CONNECTION_FAILURE);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());

        controller.handleCommand(new AddNewGameParametersControl(new GameParameters(2, "AfterScore")));
        assertTrue(connection.addNewGameLobbyCalled, "Create command should succeed once CLI leaves WAITING_SERVER");
    }

    @Test
    void scoringSuccessRestoresMainMenuFromWaitingServer() {
        controller.handleCommand(new DBScoringCommand(2));
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());

        frontend.onDatabaseScoring(List.of(
                new GameResultEntry("Alice", 95, 2, LocalDateTime.now())
        ));
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    @Test
    void endGameLeaderboardResponseRestoresGameOverState() {
        TotemDTO alice = new TotemDTO(new Totem("Alice", ColorType.WHITE));
        TotemDTO bob = new TotemDTO(new Totem("Bob", ColorType.BLACK));
        ScoringResultsDTO results = new ScoringResultsDTO(
                List.of(alice),
                List.of(bob, alice),
                List.of(new PlayerPointDTO(alice, 80, 10), new PlayerPointDTO(bob, 60, 8))
        );

        frontend.onEndGame(10, results);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
        assertEquals(2, connection.requestedLeaderboardPlayers);

        frontend.onConnectionError(ConnectionErrorType.DB_CONNECTION_FAILURE);
        assertEquals(CliState.GAME_OVER, cliContext.getState());
    }

    @Test
    void lobbyCreationErrorsKeepMainMenuState() {
        frontend.onConnectionError(ConnectionErrorType.LOBBY_ALREADY_EXISTS);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());

        frontend.onConnectionError(ConnectionErrorType.INVALID_LOBBY_PARAMETERS);
        assertEquals(CliState.MAIN_MENU, cliContext.getState());
    }

    private static class StubConnection implements IConnectionToServer {
        boolean addNewGameLobbyCalled;
        Integer requestedLeaderboardPlayers;

        @Override public void showGames() {}
        @Override public void selectLobbyGame(String gameName) {}
        @Override public void addPlayer(ColorType color, String name) {}
        @Override public void readyToPlay() {}
        @Override public void setPosition(Integer position) {}
        @Override public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {}
        @Override public void ping() {}
        @Override public void addNewGameLobby(GameParameters gameParameters) { addNewGameLobbyCalled = true; }
        @Override public void reconnect(Totem totem, String gameId) {}
        @Override public void showPlayersInLobby() {}
        @Override public void disconnectFromPlay() {}
        @Override public void showLeaderBoard(Integer numOfPlayer) { requestedLeaderboardPlayers = numOfPlayer; }
    }
}

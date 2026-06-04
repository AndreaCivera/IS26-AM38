package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.input.commands.PlaceTotemCommand;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CliControllerPlaceTotemTest {

    private CliContext cliContext;
    private FakeConnectionToServer connection;
    private CliController controller;

    @BeforeEach
    void setUp() {
        ClientSessionContext sessionContext = new ClientSessionContext();
        cliContext = new CliContext(CliState.CHOOSING_POSITION, sessionContext);

        connection = new FakeConnectionToServer();

        controller = new CliController(
                cliContext,
                connection,
                new CardSelectionResolver(sessionContext),
                new CardPickPermissionResolver(sessionContext)
        );
    }

    @Test
    void placeTotemWithoutTotemDoesNotCallServer() {
        cliContext.setState(CliState.CHOOSING_POSITION);
        cliContext.setTotem(null);

        controller.handleCommand(new PlaceTotemCommand(2));

        assertFalse(connection.setPositionCalled);
        assertNull(connection.selectedPosition);
    }

    @Test
    void placeTotemInWrongStateDoesNotCallServer() {
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setState(CliState.WAITING_SERVER);

        controller.handleCommand(new PlaceTotemCommand(2));

        assertFalse(connection.setPositionCalled);
        assertNull(connection.selectedPosition);
    }

    @Test
    void placeTotemWithTotemAndCorrectStateCallsServer() {
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setState(CliState.CHOOSING_POSITION);

        controller.handleCommand(new PlaceTotemCommand(4));

        assertTrue(connection.setPositionCalled);
        assertEquals(4, connection.selectedPosition);
        assertEquals(CliState.CHOOSING_POSITION, cliContext.getState());
    }

    @Test
    void placeTotemAcceptsFirstBiddingCell() {
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setState(CliState.CHOOSING_POSITION);

        controller.handleCommand(new PlaceTotemCommand(0));

        assertTrue(connection.setPositionCalled);
        assertEquals(0, connection.selectedPosition);
    }

    @Test
    void placeTotemAcceptsLastBiddingCell() {
        cliContext.setTotem(new Totem("Aurora", ColorType.YELLOW));
        cliContext.setState(CliState.CHOOSING_POSITION);

        controller.handleCommand(new PlaceTotemCommand(6));

        assertTrue(connection.setPositionCalled);
        assertEquals(6, connection.selectedPosition);
    }

    private static class FakeConnectionToServer implements IConnectionToServer {

        private boolean setPositionCalled = false;
        private Integer selectedPosition = null;

        @Override
        public void setPosition(Integer position) {
            this.setPositionCalled = true;
            this.selectedPosition = position;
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

        @Override
        public void showLeaderBoard(Integer numOfPlayer) {
        }
    }
}
package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.input.commands.PickCardCommand;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.network.game.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class CliControllerPickCardTest {

    private CliContext cliContext;
    private FakeConnectionToServer connection;
    private FakeCardSelectionResolver cardSelectionResolver;
    private FakeCardPickPermissionResolver cardPickPermissionResolver;
    private CliController controller;

    private CardId characterId;
    private CardId buildingId;

    @BeforeEach
    void setUp() {
        ClientSessionContext sessionContext = new ClientSessionContext();
        cliContext = new CliContext(CliState.CHOOSING_CARD, sessionContext);

        connection = new FakeConnectionToServer();
        cardSelectionResolver = new FakeCardSelectionResolver();
        cardPickPermissionResolver = new FakeCardPickPermissionResolver();

        controller = new CliController(
                cliContext,
                connection,
                cardSelectionResolver,
                cardPickPermissionResolver
        );

        characterId = firstCardMatching(CardId::isCharacter);
        buildingId = firstCardMatching(CardId::isBuilding);
    }

    @Test
    void pickCardInWrongStateDoesNotCallServer() {
        cliContext.setState(CliState.WAITING_SERVER);

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertFalse(connection.chooseCardCalled);
    }

    @Test
    void pickCardWithAvailableCardsAndEmptyPickDoesNotCallServer() {
        cardPickPermissionResolver.validPickAvailable = true;

        controller.handleCommand(new PickCardCommand(List.of()));

        assertFalse(connection.chooseCardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void pickCardWithNoAvailableCardsAndNonEmptyPickDoesNotCallServer() {
        cardPickPermissionResolver.validPickAvailable = false;

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertFalse(connection.chooseCardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void pickCardWithNoAvailableCardsAndEmptyPickCallsServerWithEmptyLists() {
        cardPickPermissionResolver.validPickAvailable = false;

        controller.handleCommand(new PickCardCommand(List.of()));

        assertTrue(connection.chooseCardCalled);
        assertTrue(connection.selectedCharacters.isEmpty());
        assertTrue(connection.selectedBuildings.isEmpty());
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void pickCardCallsValidatePicksBeforeResolvingSelection() {
        cardPickPermissionResolver.validPickAvailable = true;

        CardDTO character = new CardDTO(characterId);
        cardSelectionResolver.addSelection(CardSelection.character(character));

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertTrue(cardPickPermissionResolver.validatePicksCalled);
        assertTrue(cardSelectionResolver.resolveCalled);
    }

    @Test
    void validCharacterPickCallsServerWithSelectedCharacter() {
        cardPickPermissionResolver.validPickAvailable = true;

        CardDTO character = new CardDTO(characterId);
        cardSelectionResolver.addSelection(CardSelection.character(character));

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertTrue(connection.chooseCardCalled);
        assertEquals(List.of(character), connection.selectedCharacters);
        assertTrue(connection.selectedBuildings.isEmpty());
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void validBuildingPickCallsServerWithSelectedBuilding() {
        cardPickPermissionResolver.validPickAvailable = true;

        CardDTO building = new CardDTO(buildingId);
        cardSelectionResolver.addSelection(CardSelection.building(building));

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.LOWER, 1))));

        assertTrue(connection.chooseCardCalled);
        assertTrue(connection.selectedCharacters.isEmpty());
        assertEquals(List.of(building), connection.selectedBuildings);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void validCharacterAndBuildingPickCallsServerWithBothLists() {
        cardPickPermissionResolver.validPickAvailable = true;

        CardDTO character = new CardDTO(characterId);
        CardDTO building = new CardDTO(buildingId);

        cardSelectionResolver.addSelection(CardSelection.character(character));
        cardSelectionResolver.addSelection(CardSelection.building(building));

        controller.handleCommand(new PickCardCommand(List.of(
                new CardPickInput(CardRow.UPPER, 1),
                new CardPickInput(CardRow.LOWER, 1)
        )));

        assertTrue(connection.chooseCardCalled);
        assertEquals(List.of(character), connection.selectedCharacters);
        assertEquals(List.of(building), connection.selectedBuildings);
        assertEquals(CliState.WAITING_SERVER, cliContext.getState());
    }

    @Test
    void duplicatedPickDoesNotCallServer() {
        cardPickPermissionResolver.validPickAvailable = true;

        CardDTO character = new CardDTO(characterId);
        cardSelectionResolver.addSelection(CardSelection.character(character));

        CardPickInput pick = new CardPickInput(CardRow.UPPER, 1);

        controller.handleCommand(new PickCardCommand(List.of(pick, pick)));

        assertFalse(connection.chooseCardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void validatePicksExceptionDoesNotCallServer() {
        cardPickPermissionResolver.validPickAvailable = true;
        cardPickPermissionResolver.exceptionOnValidate = new IllegalArgumentException("invalid pick");

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertFalse(connection.chooseCardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    @Test
    void selectionResolverExceptionDoesNotCallServer() {
        cardPickPermissionResolver.validPickAvailable = true;
        cardSelectionResolver.exceptionOnResolve = new IllegalArgumentException("invalid selection");

        controller.handleCommand(new PickCardCommand(List.of(new CardPickInput(CardRow.UPPER, 1))));

        assertFalse(connection.chooseCardCalled);
        assertEquals(CliState.CHOOSING_CARD, cliContext.getState());
    }

    private CardId firstCardMatching(Predicate<CardId> predicate) {
        return Arrays.stream(CardId.values())
                .filter(predicate)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing card id for test"));
    }

    private static class FakeCardPickPermissionResolver extends CardPickPermissionResolver {

        private boolean validPickAvailable = true;
        private boolean validatePicksCalled = false;
        private RuntimeException exceptionOnValidate;

        private FakeCardPickPermissionResolver() {
            super(new ClientSessionContext());
        }

        @Override
        public boolean hasAnyValidPickAvailable() {
            return validPickAvailable;
        }

        @Override
        public void validatePicks(List<CardPickInput> picks) {
            validatePicksCalled = true;

            if (exceptionOnValidate != null) {
                throw exceptionOnValidate;
            }
        }
    }

    private static class FakeCardSelectionResolver extends CardSelectionResolver {

        private final Queue<CardSelection> selections = new ArrayDeque<>();
        private boolean resolveCalled = false;
        private RuntimeException exceptionOnResolve;

        private FakeCardSelectionResolver() {
            super(new ClientSessionContext());
        }

        private void addSelection(CardSelection selection) {
            selections.add(selection);
        }

        @Override
        public CardSelection resolveCardSelection(CardRow cardRow, int index) {
            resolveCalled = true;

            if (exceptionOnResolve != null) {
                throw exceptionOnResolve;
            }

            CardSelection selection = selections.poll();

            if (selection == null) {
                throw new IllegalStateException("No fake selection configured");
            }

            return selection;
        }
    }

    private static class FakeConnectionToServer implements IConnectionToServer {

        private boolean chooseCardCalled = false;
        private List<CardDTO> selectedCharacters = List.of();
        private List<CardDTO> selectedBuildings = List.of();

        @Override
        public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
            this.chooseCardCalled = true;
            this.selectedCharacters = selectedCharacters;
            this.selectedBuildings = selectedBuilding;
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
package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.gui.observablemodel.GameStateObservable;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.beans.value.ObservableValue;

import java.util.ArrayList;
import java.util.List;

public class BoardGameController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final IConnectionToServer server;

    public BoardGameController(GuiRouter router, GuiContext guiContext) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = router.getConnectionToServer();
    }

    public GameStateObservable getGameState() {
        return guiContext.getGameStateObservable();
    }

    public ObservableValue<String> playerNameProperty() {
        return guiContext.totemProperty()
                .map(t -> t != null ? t.getPlayerName() : "");
    }

    public ObservableValue<String> scoreProperty() {
        return guiContext.gameNameProperty();
    }

    public void sendSelectedCards(List<CardId> selectedCharacters,
                               List<CardId> selectedBuildings) {
        List<CardDTO> characters = new ArrayList<>();
        List<CardDTO> buildings = new ArrayList<>();
        for(CardId cardId : selectedCharacters) {
            characters.add(new CardDTO(cardId));
        }
        for(CardId cardId : selectedBuildings) {
            buildings.add(new CardDTO(cardId));
        }

        server.chooseCard(characters, buildings);
    }

    public void handlePlaceTotem(int position) {
        server.setPosition(position);
    }

    public void handleReady() {
        server.readyToPlay();
    }

    public void handleExitGame() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void handleShowPlayers() {
        server.showPlayersInLobby();
    }

    public boolean isMyTurn() {
        return !getGameState().getTotemsOrder().isEmpty()
                && guiContext.isMyTotem(
                getGameState().getTotemsOrder().get(0).toModel()
        );
    }

    public void selectPosition(Integer position) {
        server.setPosition(position);
    }

    public int getCurrentRound() {
        return guiContext.roundNumberProperty().get();
    }
}
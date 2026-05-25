package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.gui.observablemodel.GameStateObservable;
import javafx.beans.property.StringProperty;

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

    // =========================
    // ✅ ACCESSO AL MODEL
    // =========================
    public GameStateObservable getGameState() {
        return guiContext.getGameStateObservable();
    }

    // =========================
    // ✅ BINDING UTILI UI
    // =========================

    public StringProperty playerNameProperty() {
        return guiContext.totemProperty()
                .map(t -> t != null ? t.getPlayerName() : "");
    }

    public StringProperty scoreProperty() {
        // esempio semplice (puoi migliorarlo)
        return guiContext.gameNameProperty();
    }

    // =========================
    // ✅ AZIONI UTENTE
    // =========================

    public void handlePickCard(List<CardDTO> chosenCards) {
        server.chooseCard(chosenCards);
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

    // =========================
    // ✅ HELPERS PER VIEW
    // =========================

    public boolean isMyTurn() {
        return !getGameState().getTotemsOrder().isEmpty()
                && guiContext.isMyTotem(
                getGameState().getTotemsOrder().get(0).toModel()
        );
    }

    public int getCurrentRound() {
        return guiContext.roundNumberProperty().get();
    }
}
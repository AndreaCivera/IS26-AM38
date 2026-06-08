package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.util.List;
import java.util.Map;

public class GuiContext extends ClientSessionContext {

    private final ObjectProperty<GameStateObservable> gameStateObservable =
            new SimpleObjectProperty<>(new GameStateObservable());

    private final BooleanProperty waitingReconnectionProperty =
            new SimpleBooleanProperty(false);

    private final ObservableList<GameResultEntry> scoringResultsObservable =
            FXCollections.observableArrayList();

    private final ObjectProperty<GuiState> guiStateObjectProperty = new SimpleObjectProperty<>();

    private final ObjectProperty<Totem> totemProperty = new SimpleObjectProperty<>();
    private final StringProperty gameNameProperty = new SimpleStringProperty();
    private final BooleanProperty runningProperty = new SimpleBooleanProperty(true);

    private final IntegerProperty positionProperty = new SimpleIntegerProperty();

    public int getRoundNumberProperty() {
        return roundNumberProperty.get();
    }

    public IntegerProperty roundNumberPropertyProperty() {
        return roundNumberProperty;
    }

    private final IntegerProperty roundNumberProperty = new SimpleIntegerProperty();

    private final ObservableMap<VirtualTotem, PlayerState> lobbyPlayersState =
            FXCollections.observableHashMap();


    private final BooleanProperty readyProperty = new SimpleBooleanProperty(false);

    private final ObjectProperty<List<GameParameters>> availableGamesProperty =
            new SimpleObjectProperty<>(List.of());

    public GuiContext() {
        super();
    }

    // =========================
    // ✅ ACCESSO OSSERVABILE
    // =========================
    public GameStateObservable getGameStateObservable() {
        return gameStateObservable.get();
    }

    public ObjectProperty<GameStateObservable> gameStateObservableProperty() {
        return gameStateObservable;
    }

    // =========================
    // ✅ OBSERVABLE DIRETTI (NO MAP)
    // =========================
    public ObjectProperty<BiddingTrailObservable> biddingTrailProperty() {
        return getGameStateObservable().biddingTrailProperty();
    }

    public ObjectProperty<CardOnBoardObservable> cardOnBoardProperty() {
        return getGameStateObservable().cardOnBoardProperty();
    }

    public ObservableList<PlayerHandObservable> playerHands() {
        return getGameStateObservable().getPlayerHands();
    }

    public ObservableList<TotemObservable> totemsOrder() {
        return getGameStateObservable().getTotemsOrder();
    }

    public ObservableList<GameResultEntry> getScoringResultsObservable() {
        return scoringResultsObservable;
    }

    // =========================
    // ✅ SETTER BASE
    // =========================
    public StringProperty gameNameProperty() { return gameNameProperty; }
    public BooleanProperty runningProperty() { return runningProperty; }
    public IntegerProperty positionProperty() { return positionProperty; }
    public ObjectProperty<GuiState> getGuiStateProperty(){
        return guiStateObjectProperty;
    }
    public IntegerProperty roundNumberProperty() { return roundNumberProperty; }

    public BooleanProperty readyProperty() { return readyProperty; }
    public ObjectProperty<List<GameParameters>> availableGamesProperty() { return availableGamesProperty; }

    // =========================
    // ✅ UPDATE MODEL (🔥 CORE)
    // =========================
    @Override
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        super.setVirtualGameState(virtualGameState);

        if (Platform.isFxApplicationThread()) {
            getGameStateObservable().setModel(virtualGameState);
        } else {
            Platform.runLater(() ->
                    getGameStateObservable().setModel(virtualGameState)
            );
        }
    }

    public void updateGameState(VirtualGameState virtualGameState) {
        Platform.runLater(() -> {
            getGameStateObservable().updateFromModel(virtualGameState);
        });
    }

    // =========================
    // ALTRI SETTER
    // =========================

    public void setScoringResultsContext(List<GameResultEntry> scoringResults){
        System.out.println("[DEBUG - Context] setScoringResultsContext chiamato! Dati ricevuti: " + (scoringResults != null ? scoringResults.size() : "NULL"));
        Platform.runLater(() -> {
            this.scoringResultsObservable.clear();
            if (scoringResults != null) {
                this.scoringResultsObservable.addAll(scoringResults);
            }
            System.out.println("[DEBUG - Context] ObservableList aggiornata. Nuovo size: " + this.scoringResultsObservable.size());
        });
    }

    public void setRoundNumber(Integer roundNumber) {
        Platform.runLater(() ->
                this.roundNumberProperty.set(roundNumber != null ? roundNumber : 0)
        );
    }

    public void setPosition(Integer position, VirtualTotem totem) {
        Platform.runLater(() ->
                this.positionProperty.set(position != null ? position : 0)
        );
    }

    @Override
    public void setGameName(String gameName) {
        super.setGameName(gameName);
        Platform.runLater(() -> this.gameNameProperty.set(gameName));
    }

    @Override
    public void setRunning(boolean running) {
        super.setRunning(running);
        Platform.runLater(() -> this.runningProperty.set(running));
    }

    public void setReady(boolean ready) {
        Platform.runLater(() ->
                this.readyProperty.set(ready)
        );
    }

    public void setAvailableGames(List<GameParameters> games) {
        Platform.runLater(() ->
                this.availableGamesProperty.set(games != null ? games : List.of())
        );
    }

    public ObjectProperty<Totem> totemProperty() {
        return totemProperty;
    }

    public Totem getTotem() {
        return totemProperty.get();
    }

    public void setTotem(Totem totem) {
        this.totemProperty.set(totem);
    }

    // =========================
    // UTILITY
    // =========================
    public boolean isMyTotem(VirtualTotem vt) {
        if (vt == null || getTotem() == null) return false;
        return vt.compare(getTotem());
    }

    public void setLobbyPlayersState(Map<VirtualTotem, PlayerState> map) {
        Platform.runLater(() -> {

            lobbyPlayersState.clear();

            if (map != null) {
                lobbyPlayersState.putAll(map);
            }
        });
    }

    public ObservableMap<VirtualTotem, PlayerState> getLobbyPlayersState() {
        return lobbyPlayersState;
    }

    public void updatePlayerState(VirtualTotem totem, PlayerState state) {
        Platform.runLater(() -> {
            lobbyPlayersState.put(totem, state);
        });
    }

    public GuiState getGuiStateObjectProperty() {
        return guiStateObjectProperty.get();
    }

    public GuiState getGuiState() {
        return guiStateObjectProperty.get();
    }

    public BooleanProperty waitingReconnectionProperty() {
        return waitingReconnectionProperty;
    }

    public boolean isWaitingReconnection() {
        return waitingReconnectionProperty.get();
    }

    public void setWaitingReconnection(boolean waiting) {
        Platform.runLater(() ->
                this.waitingReconnectionProperty.set(waiting)
        );
    }

    public void setState(GuiState guiState) {
        guiStateObjectProperty.set(guiState);
    }
}
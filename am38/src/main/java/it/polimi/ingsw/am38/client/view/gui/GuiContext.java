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

/**
 * GUI-specific session context used to store observable client state.
 * <p>
 * This class extends {@link ClientSessionContext} by exposing JavaFX properties
 * and observable collections used by the GUI layer.
 * </p>
 */
public class GuiContext extends ClientSessionContext {

    /**
     * The observable representation of the current game state.
     */
    private final ObjectProperty<GameStateObservable> gameStateObservable =
            new SimpleObjectProperty<>(new GameStateObservable());

    /**
     * Indicates whether the client is waiting for reconnection.
     */
    private final BooleanProperty waitingReconnectionProperty =
            new SimpleBooleanProperty(false);

    /**
     * The observable list of scoring results retrieved from the database.
     */
    private final ObservableList<GameResultEntry> scoringResultsObservable =
            FXCollections.observableArrayList();

    /**
     * The current GUI state.
     */
    private final ObjectProperty<GuiState> guiStateObjectProperty = new SimpleObjectProperty<>();

    /**
     * The totem assigned to the current player.
     */
    private final ObjectProperty<Totem> totemProperty = new SimpleObjectProperty<>();

    /**
     * The name of the current game.
     */
    private final StringProperty gameNameProperty = new SimpleStringProperty();

    /**
     * Indicates whether the game is currently running.
     */
    private final BooleanProperty runningProperty = new SimpleBooleanProperty(true);

    /**
     * The current selected or assigned position.
     */
    private final IntegerProperty positionProperty = new SimpleIntegerProperty();

    /**
     * Returns the property containing the current round number.
     *
     * @return the round number property
     */
    public IntegerProperty roundNumberPropertyProperty() {
        return roundNumberProperty;
    }

    /**
     * The current round number.
     */
    private final IntegerProperty roundNumberProperty = new SimpleIntegerProperty();

    /**
     * The observable map containing lobby players and their states.
     */
    private final ObservableMap<VirtualTotem, PlayerState> lobbyPlayersState =
            FXCollections.observableHashMap();

    /**
     * Indicates whether the current player is ready.
     */
    private final BooleanProperty readyProperty = new SimpleBooleanProperty(false);

    /**
     * The list of available games.
     */
    private final ObjectProperty<List<GameParameters>> availableGamesProperty =
            new SimpleObjectProperty<>(List.of());

    /**
     * Creates a new GUI context.
     */
    public GuiContext() {
        super();
    }

    /**
     * Returns the observable game state.
     *
     * @return the observable game state
     */
    public GameStateObservable getGameStateObservable() {
        return gameStateObservable.get();
    }

    /**
     * Returns the observable list of scoring results.
     *
     * @return the scoring results observable list
     */
    public ObservableList<GameResultEntry> getScoringResultsObservable() {
        return scoringResultsObservable;
    }

    /**
     * Returns the property containing the current game name.
     *
     * @return the game name property
     */
    public StringProperty gameNameProperty() { return gameNameProperty; }

    /**
     * Returns the property containing the current GUI state.
     *
     * @return the GUI state property
     */
    public ObjectProperty<GuiState> getGuiStateProperty(){
        return guiStateObjectProperty;
    }

    /**
     * Returns the property indicating whether the player is ready.
     *
     * @return the ready property
     */
    public BooleanProperty readyProperty() { return readyProperty; }

    /**
     * Returns the property containing the available games.
     *
     * @return the available games property
     */
    public ObjectProperty<List<GameParameters>> availableGamesProperty() { return availableGamesProperty; }

    /**
     * Sets the current virtual game state and updates the observable game state.
     *
     * @param virtualGameState the virtual game state to set
     */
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

    /**
     * Updates the scoring results stored in the GUI context.
     *
     * @param scoringResults the scoring results to display
     */
    public void setScoringResultsContext(List<GameResultEntry> scoringResults){
        Platform.runLater(() -> {
            this.scoringResultsObservable.clear();
            if (scoringResults != null) {
                this.scoringResultsObservable.addAll(scoringResults);
            }
        });
    }

    /**
     * Sets the current round number.
     *
     * @param roundNumber the round number to set
     */
    public void setRoundNumber(Integer roundNumber) {
        Platform.runLater(() ->
                this.roundNumberProperty.set(roundNumber != null ? roundNumber : 0)
        );
    }

    /**
     * Sets the current position.
     *
     * @param position the position to set
     * @param totem the totem associated with the position
     */
    public void setPosition(Integer position, VirtualTotem totem) {
        Platform.runLater(() ->
                this.positionProperty.set(position != null ? position : 0)
        );
    }

    /**
     * Sets the current game name.
     *
     * @param gameName the game name to set
     */
    @Override
    public void setGameName(String gameName) {
        super.setGameName(gameName);
        Platform.runLater(() -> this.gameNameProperty.set(gameName));
    }

    /**
     * Sets whether the game is running.
     *
     * @param running {@code true} if the game is running, otherwise {@code false}
     */
    @Override
    public void setRunning(boolean running) {
        super.setRunning(running);
        Platform.runLater(() -> this.runningProperty.set(running));
    }

    /**
     * Sets whether the current player is ready.
     *
     * @param ready {@code true} if the player is ready, otherwise {@code false}
     */
    public void setReady(boolean ready) {
        Platform.runLater(() ->
                this.readyProperty.set(ready)
        );
    }

    /**
     * Sets the available games.
     *
     * @param games the available games to set
     */
    public void setAvailableGames(List<GameParameters> games) {
        Platform.runLater(() ->
                this.availableGamesProperty.set(games != null ? games : List.of())
        );
    }

    /**
     * Returns the totem assigned to the current player.
     *
     * @return the current player's totem
     */
    public Totem getTotem() {
        return totemProperty.get();
    }

    /**
     * Sets the totem assigned to the current player.
     *
     * @param totem the totem to set
     */
    public void setTotem(Totem totem) {
        this.totemProperty.set(totem);
    }

    /**
     * Checks whether the specified virtual totem belongs to the current player.
     *
     * @param vt the virtual totem to check
     * @return {@code true} if the virtual totem belongs to the current player, otherwise {@code false}
     */
    public boolean isMyTotem(VirtualTotem vt) {
        if (vt == null || getTotem() == null) return false;
        return vt.compare(getTotem());
    }

    /**
     * Sets the lobby players and their states.
     *
     * @param map the map of lobby players and their states
     */
    public void setLobbyPlayersState(Map<VirtualTotem, PlayerState> map) {
        Platform.runLater(() -> {

            lobbyPlayersState.clear();

            if (map != null) {
                lobbyPlayersState.putAll(map);
            }
        });
    }

    /**
     * Returns the observable map of lobby players and their states.
     *
     * @return the lobby players state map
     */
    public ObservableMap<VirtualTotem, PlayerState> getLobbyPlayersState() {
        return lobbyPlayersState;
    }

    /**
     * Updates the state of a player in the lobby.
     *
     * @param totem the player's virtual totem
     * @param state the new player state
     */
    public void updatePlayerState(VirtualTotem totem, PlayerState state) {
        Platform.runLater(() -> {
            lobbyPlayersState.put(totem, state);
        });
    }

    /**
     * Returns the current GUI state.
     *
     * @return the current GUI state
     */
    public GuiState getGuiState() {
        return guiStateObjectProperty.get();
    }

    /**
     * Sets whether the client is waiting for reconnection.
     *
     * @param waiting {@code true} if the client is waiting for reconnection, otherwise {@code false}
     */
    public void setWaitingReconnection(boolean waiting) {
        Platform.runLater(() ->
                this.waitingReconnectionProperty.set(waiting)
        );
    }

    /**
     * Sets the current GUI state.
     *
     * @param guiState the GUI state to set
     */
    public void setState(GuiState guiState) {
        guiStateObjectProperty.set(guiState);
    }

    /**
     * Returns the current virtual game state.
     *
     * @return the current virtual game state
     */
    @Override
    public VirtualGameState getVirtualGameState() {
        return super.getVirtualGameState();
    }
}
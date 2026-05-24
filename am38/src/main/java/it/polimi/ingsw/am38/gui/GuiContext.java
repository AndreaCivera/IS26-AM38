package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;

import java.util.List;
import java.util.Map;

public class GuiContext extends ClientSessionContext {

    // non posso usare le variabili ereditate da ClientSessionContext perché
    // non sono delle property, quindi le devo per forza creare

    private final ObjectProperty<VirtualGameState> virtualGameStateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Totem> totemProperty = new SimpleObjectProperty<>();
    private final StringProperty gameNameProperty = new SimpleStringProperty();
    private final BooleanProperty runningProperty = new SimpleBooleanProperty(true);

    // Dati primitivi indipendenti
    private final IntegerProperty positionProperty = new SimpleIntegerProperty();
    private final IntegerProperty roundNumberProperty = new SimpleIntegerProperty();

    // =========================
    // ✅ STATO LOBBY (SOURCE OF TRUTH)
    // =========================
    // uso una Map perché voglio anche lo stato dei player
    private final ObjectProperty<Map<VirtualTotem, PlayerState>> lobbyPlayersState =
            new SimpleObjectProperty<>(Map.of());

    // =========================
    // ✅ STATO READY (solo mio)
    // =========================
    private final BooleanProperty readyProperty = new SimpleBooleanProperty(false);

    // =========================
    // ✅ LISTA GIOCHI DISPONIBILI
    // =========================
    private final ObjectProperty<List<GameParameters>> availableGamesProperty =
            new SimpleObjectProperty<>(List.of());

    public GuiContext() {
        super();
    }

    // il fatto è che non voglio creare delle Propriety di ogni sottocampo di virtualGameState
    // (virtualPlayerHands, biddingCards, upperCards...)
    // ricorro a una strategia di Java 21+ che utilizza le map sugli oggetti osservabili

    public ObservableValue<VirtualBiddingTrail> biddingTrailObservable() {
        return virtualGameStateProperty.map(VirtualGameState::getBiddingTrail);
        // aggancio l'oggetto BiddingTrail aggiornato a virtualGameStateProperty
        // con map filtro questo oggetto BiddingTrail aggiornato e lo restituisco
    }

    public ObservableValue<List<VirtualPlayerHand>> playerHandsObservable() {
        return virtualGameStateProperty.map(VirtualGameState::getPlayerHands);
    }

    public ObservableValue<List<VirtualTotem>> totemsOrderObservable() {
        return virtualGameStateProperty.map(VirtualGameState::getTotemsOrder);
    }

    public ObservableValue<VirtualCardOnBoard> cardOnBoardObservable() {
        return virtualGameStateProperty.map(VirtualGameState::getCardOnBoard);
    }

    // restituisco le proprietà
    public StringProperty gameNameProperty() { return gameNameProperty; }
    public BooleanProperty runningProperty() { return runningProperty; }
    public IntegerProperty positionProperty() { return positionProperty; }
    public IntegerProperty roundNumberProperty() { return roundNumberProperty; }
    public ObjectProperty<VirtualGameState> virtualGameStateProperty() { return virtualGameStateProperty; }
    public ObjectProperty<Map<VirtualTotem, PlayerState>> lobbyPlayersStateProperty() { return lobbyPlayersState; }
    public BooleanProperty readyProperty() { return readyProperty; }
    public ObjectProperty<List<GameParameters>> availableGamesProperty() { return availableGamesProperty; }

    public void setRoundNumber(Integer roundNumber) {
        Platform.runLater(() ->
                this.roundNumberProperty.set(roundNumber != null ? roundNumber : 0)
        );
    }

    public void setPosition(Integer position, VirtualTotem totem) {
        Platform.runLater(() -> {
            this.positionProperty.set(position != null ? position : 0);
            //this.setTotem(totem);
        });
    }

    // setter, solo per i campi di VirtualGameState! non più per i sottocampi
    @Override
    public void setVirtualGameState(VirtualGameState virtualGameState) {

        super.setVirtualGameState(virtualGameState);
        // NECESSARIO! Fa override, va aggiornato però ClientSessionContext,
        // che non veniva aggiornato perché GameContext usa questo override!

        Platform.runLater(() ->
                this.virtualGameStateProperty.set(virtualGameState)
        );
    }

    @Override
    public void setGameName(String gameName) {
        super.setGameName(gameName);
        Platform.runLater(() ->
                this.gameNameProperty.set(gameName)
        );
    }

    @Override
    public void setRunning(boolean running) {
        super.setRunning(running);
        Platform.runLater(() ->
                this.runningProperty.set(running)
        );
    }

    // =========================
    // ✅ SET LOBBY STATE
    // =========================
    public void setLobbyPlayersState(Map<VirtualTotem, PlayerState> map) {
        Platform.runLater(() ->
                this.lobbyPlayersState.set(map != null ? map : Map.of())
        );
    }

    // =========================
    // ✅ READY SETTER
    // =========================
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
        Platform.runLater(() ->
                this.totemProperty.set(totem)
        );
    }

    // =========================
    // ✅ UTILITY PLAYER IDENTIFICATION
    // =========================
    public boolean isMyTotem(VirtualTotem vt) {
        if (vt == null || getTotem() == null) return false;
        return vt.compare(getTotem());
    }

    // GIOCATA DEL SECOLO
    public void refreshState() {

        // Prendo il VirtualGameState che GameContext ha aggiornato
        VirtualGameState updatedState = super.getVirtualGameState();

        Platform.runLater(() -> {
            // Questo reset forza la Property a scatenare tutti i .map() derivati,
            // anche se l'istanza dell'oggetto è la stessa!
            this.virtualGameStateProperty.set(null);
            this.virtualGameStateProperty.set(updatedState);
        });
    }
}
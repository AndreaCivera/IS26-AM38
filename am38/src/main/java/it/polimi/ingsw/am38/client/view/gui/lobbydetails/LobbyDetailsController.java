package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.MapChangeListener;

import java.util.ArrayList;
import java.util.List;

public class LobbyDetailsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext context;
    private final LobbyDetailsView view;

    private final BooleanProperty joinedProperty = new SimpleBooleanProperty(false);
    private final List<Runnable> cleanupActions = new ArrayList<>();

    public LobbyDetailsController(GuiRouter router, IConnectionToServer server, GuiContext context, LobbyDetailsView view) {
        this.router = router;
        this.context = context;
        this.server = server;
        this.view = view;

        initialize();
    }

    private void initialize() {
        // --- 1. SETUP BINDINGS (Disabilitazione pulsanti) ---
        BooleanBinding waitingForServer = context.getGuiStateProperty().isEqualTo(GuiState.WAITING_FOR_SERVER);

        view.getJoinBtn().disableProperty().bind(joinedProperty.or(waitingForServer));
        cleanupActions.add(() -> view.getJoinBtn().disableProperty().unbind());

        view.getReadyBtn().disableProperty().bind(context.readyProperty().or(waitingForServer));
        cleanupActions.add(() -> view.getReadyBtn().disableProperty().unbind());

        view.getLeaveBtn().disableProperty().bind(waitingForServer);
        cleanupActions.add(() -> view.getLeaveBtn().disableProperty().unbind());

        // --- 2. AZIONI DEI PULSANTI ---
        view.getJoinBtn().setOnAction(e -> {
            String name = view.getNameInput().getText();
            ColorType color = view.getColorInput().getValue();

            if (name == null || name.isBlank() || color == null) {
                view.getErrorLabel().setText("Fill all fields");
                return;
            }

            view.getErrorLabel().setText("");
            server.addPlayer(color, name);
            server.showPlayersInLobby();
            joinedProperty.set(true);
        });

        view.getReadyBtn().setOnAction(e -> {
            server.readyToPlay();
            server.showPlayersInLobby();
        });

        view.getLeaveBtn().setOnAction(e -> {
            view.showLoadingOverlay("Leaving lobby...");
            context.setState(GuiState.WAITING_FOR_SERVER);
            server.disconnectFromPlay();
        });

        view.getRefreshBtn().setOnAction(
                e -> server.showPlayersInLobby()
        );

        // --- 3. REATTIVITA' (Listener sui dati) ---
        MapChangeListener<VirtualTotem, PlayerState> mapListener = change -> {
            if (change.wasAdded() && !change.wasRemoved()) {
                VirtualTotem newPlayer = change.getKey();
                if (!context.isMyTotem(newPlayer)) {
                    view.showJoinNotification(newPlayer.getPlayerName());
                }
            }
            refreshViewPlayers();
        };
        context.getLobbyPlayersState().addListener(mapListener);
        cleanupActions.add(() -> context.getLobbyPlayersState().removeListener(mapListener));

        ChangeListener<Boolean> readyListener = (obs, oldVal, newVal) -> {
            view.getReadyBtn().setText(newVal ? "Ready ✅" : "Confirm Ready");
        };
        context.readyProperty().addListener(readyListener);
        cleanupActions.add(() -> context.readyProperty().removeListener(readyListener));

        // --- 4. GESTIONE CHIUSURA E CLEANUP ---
        view.setOnDestroyHook(this::performCleanup);

        // --- 5. INITIAL FETCH ---
        refreshViewPlayers();
        server.showPlayersInLobby();
    }

    private void refreshViewPlayers() {
        // Passiamo i dati alla view, usando un Predicate per farle capire chi è "Me" senza darle il Context
        view.updatePlayers(context.getLobbyPlayersState(), context::isMyTotem);
    }

    private void performCleanup() {
        System.out.println("[DEBUG - Controller] Pulizia dei Listener e Bindings per LobbyDetailsController");
        for (Runnable cleanup : cleanupActions) {
            try {
                cleanup.run();
            } catch (Exception e) {
                System.err.println("Errore nel cleanup: " + e.getMessage());
            }
        }
        cleanupActions.clear();
    }
}
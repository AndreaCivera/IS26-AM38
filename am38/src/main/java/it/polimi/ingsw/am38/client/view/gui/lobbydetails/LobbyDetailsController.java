package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.MapChangeListener;
import javafx.util.Subscription;

import java.util.ArrayList;
import java.util.List;

public class LobbyDetailsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext context;
    private final LobbyDetailsView view;

    private final List<Runnable> cleanupActions = new ArrayList<>();

    private final GuiNotificationContext guiNotificationContext;


    public LobbyDetailsController(GuiRouter router, IConnectionToServer server, GuiContext context, GuiNotificationContext guiNotificationContext, LobbyDetailsView view) {

        this.router = router;
        this.context = context;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        this.view = view;

        initialize();
    }

    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setErroreAction(this::handleErroreAction);






        // --- 1. SETUP BINDINGS (Passati incapsulati alla View) ---
        view.setupButtonBindings(
                context.getGuiStateProperty().isEqualTo(GuiState.WAITING_FOR_SERVER),
                context.readyProperty()
        );
        cleanupActions.add(view::unbindButtons);

        // --- 2. AZIONI INTERCETTATE DALLE CALLBACK ---
        view.setJoinAction((name, color) -> {
            if (name == null || name.isBlank() || color == null) {
                view.setErrorText("Fill all fields");
                return;
            }

            view.clearErrorText();
            server.addPlayer(color, name);
            server.showPlayersInLobby();
            view.setJoined(true);
        });

        view.setReadyAction(() -> {
            server.readyToPlay();
            server.showPlayersInLobby();
        });

        view.setLeaveAction(() -> {
            view.showLoadingOverlay("Leaving lobby...");
            context.setState(GuiState.WAITING_FOR_SERVER);
            server.disconnectFromPlay();
        });

        view.setRefreshAction(server::showPlayersInLobby);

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

        ChangeListener<Boolean> readyListener = (obs, oldVal, newVal) -> view.setReadyButtonText(newVal);
        context.readyProperty().addListener(readyListener);
        cleanupActions.add(() -> context.readyProperty().removeListener(readyListener));

        // --- 4. GESTIONE CHIUSURA E CLEANUP ---
        view.setOnDestroyHook(this::performCleanup);

        // --- 5. INITIAL FETCH ---
        refreshViewPlayers();
        server.showPlayersInLobby();
    }

    private void refreshViewPlayers() {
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



    public void handleErroreAction(){
        guiNotificationContext.triggerNotification("INFOBOX", "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software including versions of Lorem Ipsum.");
    }


}
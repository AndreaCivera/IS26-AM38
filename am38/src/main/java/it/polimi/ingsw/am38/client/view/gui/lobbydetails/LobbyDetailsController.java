package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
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

    private final IConnectionToServer server;
    private final GuiContext context;
    private final LobbyDetailsView view;

    private final List<Runnable> cleanupActions = new ArrayList<>();

    private final GuiNotificationContext guiNotificationContext;


    public LobbyDetailsController(IConnectionToServer server, GuiContext context, GuiNotificationContext guiNotificationContext, LobbyDetailsView view) {

        this.context = context;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        this.view = view;

        initialize();
    }

    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> {
                    if (newE == null) {
                        return;
                    }

                    view.showOverlay(
                            newE.getTitle(),
                            newE.getMessage(),
                            newE.getTimestamp()
                    );
                }
        );

        cleanupActions.add(notification::unsubscribe);

        view.setupButtonBindings(
                context.getGuiStateProperty().isEqualTo(GuiState.WAITING_FOR_SERVER),
                context.readyProperty()
        );
        cleanupActions.add(view::unbindButtons);

        view.setJoinAction((name, color) -> {
            if (name == null || name.isBlank() || color == null) {
                view.setErrorText("Fill all fields");
                return;
            }

            view.clearErrorText();

            server.addPlayer(color, name);
            server.showPlayersInLobby();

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

        view.setOnDestroyHook(this::performCleanup);

        refreshViewPlayers();
        server.showPlayersInLobby();
    }

    private void refreshViewPlayers() {
        view.updatePlayers(context.getLobbyPlayersState(), context::isMyTotem);
    }

    private void performCleanup() {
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
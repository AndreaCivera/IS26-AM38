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

/**
 * Controller for the lobby details screen.
 * <p>
 * This class handles lobby actions, updates the lobby view when players change,
 * and manages notification subscriptions and cleanup actions.
 * </p>
 */
public class LobbyDetailsController {

    /**
     * The server connection used to perform lobby operations.
     */
    private final IConnectionToServer server;

    /**
     * The shared GUI context.
     */
    private final GuiContext context;

    /**
     * The lobby details view controlled by this controller.
     */
    private final LobbyDetailsView view;

    /**
     * The cleanup actions executed when the view is destroyed.
     */
    private final List<Runnable> cleanupActions = new ArrayList<>();

    /**
     * The notification context used to observe GUI notifications.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * Creates a new lobby details controller.
     *
     * @param server the server connection used to perform lobby operations
     * @param context the shared GUI context
     * @param guiNotificationContext the notification context used to observe GUI notifications
     * @param view the lobby details view controlled by this controller
     */
    public LobbyDetailsController(IConnectionToServer server, GuiContext context, GuiNotificationContext guiNotificationContext, LobbyDetailsView view) {

        this.context = context;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        this.view = view;

        initialize();
    }

    /**
     * Initializes the controller bindings, listeners, actions, and subscriptions.
     */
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

    /**
     * Refreshes the players displayed in the lobby view.
     */
    private void refreshViewPlayers() {
        view.updatePlayers(context.getLobbyPlayersState(), context::isMyTotem);
    }

    /**
     * Executes all registered cleanup actions.
     */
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
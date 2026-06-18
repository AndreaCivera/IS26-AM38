package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

/**
 * Controller for the form menu screen.
 * <p>
 * This class handles navigation from the form menu and displays GUI
 * notifications through the associated view.
 * </p>
 */
public class FormMenuController {

    /**
     * The router used to navigate between screens.
     */
    private final GuiRouter router;

    /**
     * The form menu view controlled by this controller.
     */
    private final FormMenuView view;

    /**
     * The notification context used to observe GUI notifications.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * Creates a new form menu controller.
     *
     * @param router the router used to navigate between screens
     * @param view the form menu view controlled by this controller
     * @param guiNotificationContext the notification context used to observe GUI notifications
     */
    public FormMenuController(GuiRouter router, FormMenuView view, GuiNotificationContext guiNotificationContext) {

        this.router = router;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;

        initialize();
    }

    /**
     * Initializes notification subscriptions and button actions.
     */
    public void initialize(){

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setBtnBackAction(this::handleMenu);
        view.setBtnResultsAction(this::handleResults);
        view.setBtnJoinAction(this::handleJoinLobby);

    }

    /**
     * Navigates to the join lobby screen.
     */
    public void handleJoinLobby() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }

    /**
     * Navigates to the main menu screen.
     */
    public void handleMenu(){
        router.navigateTo(Screen.MAIN_MENU);
    }

    /**
     * Navigates to the scoreboard screen.
     */
    public void handleResults(){
        router.navigateTo(Screen.SCOREBOARD);
    }

}
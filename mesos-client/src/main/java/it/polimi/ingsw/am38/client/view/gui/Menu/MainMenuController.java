package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

/**
 * Controller for the main menu screen.
 * <p>
 * This class handles main menu actions and displays GUI notifications through
 * the associated view.
 * </p>
 */
public class MainMenuController {

    /**
     * The router used to navigate between screens.
     */
    private final GuiRouter router;

    /**
     * The main menu view controlled by this controller.
     */
    private final MainMenuView view;

    /**
     * The notification context used to observe GUI notifications.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * Creates a new main menu controller.
     *
     * @param router the router used to navigate between screens
     * @param view the main menu view controlled by this controller
     * @param guiNotificationContext the notification context used to observe GUI notifications
     */
    public MainMenuController(GuiRouter router, MainMenuView view, GuiNotificationContext guiNotificationContext) {

        this.router = router;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;

        initialize();

    }

    /**
     * Initializes notification subscriptions and button actions.
     */
    public void initialize() {
        ObjectProperty<Notification> currentNotification =
                guiNotificationContext.getCurrentNotification();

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

        view.setOnDestroyAction(notification::unsubscribe);

        view.setPlayBtnAction(this::handlePlay);
        view.setCreditsBtnAction(this::handleCredits);
    }

    /**
     * Navigates to the form menu screen.
     */
    public void handlePlay() {
        router.navigateTo(Screen.FORM_MENU);
    }

    /**
     * Navigates to the credits screen.
     */
    public void handleCredits() {
        router.navigateTo(Screen.CREDITS);
    }

}
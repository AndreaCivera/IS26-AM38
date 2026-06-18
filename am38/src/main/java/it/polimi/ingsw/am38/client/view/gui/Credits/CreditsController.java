package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;

/**
 * Controller for the credits screen.
 *
 * <p>This controller connects the {@link CreditsView} with the GUI navigation
 * system and with the notification context. It subscribes to GUI notifications
 * and forwards them to the view so they can be displayed as overlays.</p>
 *
 * <p>The controller also handles the action used to return from the credits screen
 * to the main menu.</p>
 */
public class CreditsController {

    private final GuiRouter router;
    private final CreditsView view;

    private final GuiNotificationContext guiNotificationContext;

    /**
     * Creates a new credits' controller.
     *
     * <p>The constructor stores the required dependencies and initializes the view
     * callbacks and notification subscription.</p>
     *
     * @param router                 the router used to navigate between GUI screens
     * @param guiNotificationContext the notification context observed by this controller
     * @param view                   the credits view controlled by this controller
     */
    public CreditsController(GuiRouter router, GuiNotificationContext guiNotificationContext, CreditsView view) {
        this.router = router;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;
        initialize();
    }

    /**
     * Initializes the credits' controller.
     *
     * <p>The method subscribes to the current notification property and displays
     * incoming notifications through the credits view. It also binds the back button
     * action to {@link #backToMenu()}.</p>
     */
    public void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setBackBtnAction(this::backToMenu);
    }

    /**
     * Navigates back to the main menu screen.
     */
    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }
}

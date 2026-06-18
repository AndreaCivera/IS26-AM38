package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

public class MainMenuController {

    private final GuiRouter router;
    private final MainMenuView view;
    private final GuiNotificationContext guiNotificationContext;

    public MainMenuController(GuiRouter router, MainMenuView view, GuiNotificationContext guiNotificationContext) {

        this.router = router;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;

        initialize();

    }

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

    public void handlePlay() {
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleCredits() {
        router.navigateTo(Screen.CREDITS);
    }

}
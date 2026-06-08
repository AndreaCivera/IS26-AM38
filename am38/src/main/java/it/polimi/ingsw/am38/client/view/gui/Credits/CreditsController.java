package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

public class CreditsController {

    private final GuiRouter router;
    private final CreditsView view;

    private final GuiNotificationContext guiNotificationContext;

    public CreditsController(GuiRouter router, GuiNotificationContext guiNotificationContext, CreditsView view) {
        this.router = router;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;
        initialize();
    }

    public void initialize(){

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setBackBtnAction(this::backToMenu);
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}

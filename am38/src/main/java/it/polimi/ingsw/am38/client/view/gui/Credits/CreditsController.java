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

        view.setErroreAction(this::handleErroreAction);

        view.setBackBtnAction(this::backToMenu);
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void handleErroreAction(){
        guiNotificationContext.triggerNotification("INFOBOX", "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software including versions of Lorem Ipsum.");
    }


}

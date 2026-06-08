package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

public class FormMenuController {

    private final GuiRouter router;
    private final FormMenuView view;
    private final GuiNotificationContext guiNotificationContext;

    public FormMenuController(GuiRouter router, FormMenuView view, GuiNotificationContext guiNotificationContext) {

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


        view.setBtnBackAction(this::handleMenu);
        view.setBtnResultsAction(this::handleResults);
        view.setBtnJoinAction(this::handleJoinLobby);

    }

    public void handleJoinLobby() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }


    public void handleMenu(){
        router.navigateTo(Screen.MAIN_MENU);
    }


    public void handleResults(){ router.navigateTo(Screen.SCOREBOARD);}

}

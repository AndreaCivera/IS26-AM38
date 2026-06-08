package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class GuiNotificationContext {

    private final ObjectProperty<Notification> currentNotification = new SimpleObjectProperty<>();

    public GuiNotificationContext() {}

    public ObjectProperty<Notification> currentNotificationProperty() {
        return currentNotification;
    }

    public void triggerNotification(String title, String message) {
        currentNotification.set(new Notification(title, message, System.currentTimeMillis()));
    }

    public ObjectProperty<Notification> getCurrentNotification() {
        return currentNotification;
    }
}

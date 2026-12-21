package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * Holds and manages the current GUI notification.
 */
public class GuiNotificationContext {

    /**
     * The currently active notification.
     */
    private final ObjectProperty<Notification> currentNotification = new SimpleObjectProperty<>();

    /**
     * Creates a new GUI notification context.
     */
    public GuiNotificationContext() {}

    /**
     * Returns the property containing the current notification.
     *
     * @return the current notification property
     */
    public ObjectProperty<Notification> currentNotificationProperty() {
        return currentNotification;
    }

    /**
     * Triggers a new notification with the specified title and message.
     *
     * @param title the notification title
     * @param message the notification message
     */
    public void triggerNotification(String title, String message) {
        currentNotification.set(new Notification(title, message, System.currentTimeMillis()));
    }

    /**
     * Returns the property containing the current notification.
     *
     * @return the current notification property
     */
    public ObjectProperty<Notification> getCurrentNotification() {
        return currentNotification;
    }
}
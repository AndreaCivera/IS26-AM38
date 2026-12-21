package it.polimi.ingsw.am38.client.view.gui.observableNotification;

/**
 * Represents a GUI notification.
 */
public class Notification {

    /**
     * The notification title.
     */
    String title;

    /**
     * The notification message.
     */
    String message;

    /**
     * The notification creation timestamp.
     */
    long timestamp;

    /**
     * Creates a new notification.
     *
     * @param title the notification title
     * @param message the notification message
     * @param timestamp the notification creation timestamp
     */
    public Notification(String title, String message, long timestamp) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }

    /**
     * Returns the notification title.
     *
     * @return the notification title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the notification creation timestamp.
     *
     * @return the notification creation timestamp
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the notification message.
     *
     * @return the notification message
     */
    public String getMessage() {
        return message;
    }
}
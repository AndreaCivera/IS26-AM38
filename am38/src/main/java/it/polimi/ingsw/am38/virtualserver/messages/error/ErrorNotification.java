package it.polimi.ingsw.am38.virtualserver.messages.error;

public class ErrorNotification {
    private final RuntimeException error;

    public ErrorNotification(RuntimeException error) {
        this.error = error;
    }

    public RuntimeException getError() {
        return error;
    }
}

package it.polimi.ingsw.am38.exceptions;

import java.net.Socket;

public class SocketException extends RuntimeException {
    private final Socket socket;
    private final ConnectionErrorType errorType;

    public SocketException(String message, Socket socket, ConnectionErrorType errorType) {
        super(message);
        this.socket = socket;
        this.errorType =  errorType;
    }

    public Socket getSocket() {
        return socket;
    }

    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}

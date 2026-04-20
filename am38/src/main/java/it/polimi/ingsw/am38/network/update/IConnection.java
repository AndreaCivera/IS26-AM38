package it.polimi.ingsw.am38.network.update;

public interface IConnection {
    void send(String message);
    void close();
}

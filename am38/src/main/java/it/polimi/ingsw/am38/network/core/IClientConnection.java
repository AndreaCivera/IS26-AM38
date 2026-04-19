package it.polimi.ingsw.am38.network.core;

public interface IClientConnection {
    void send(String msg);
    void close();
}

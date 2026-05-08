package it.polimi.ingsw.am38.client.network.connection;

public class ServerInfo {
    public final String ip;
    public final int port;
    public final String service;

    public ServerInfo(String ip, int port, String service) {
        this.ip = ip;
        this.port = port;
        this.service = service;
    }
}

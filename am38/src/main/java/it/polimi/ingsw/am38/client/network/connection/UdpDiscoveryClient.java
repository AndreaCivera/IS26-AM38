package it.polimi.ingsw.am38.client.network.connection;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpDiscoveryClient {

    public static ServerInfo discover(int timeoutMs) throws IOException {
        DatagramSocket socket = new DatagramSocket();
        socket.setBroadcast(true);

        byte[] request = "DISCOVER_SERVER".getBytes();

        DatagramPacket packet = new DatagramPacket(
                request,
                request.length,
                InetAddress.getByName("255.255.255.255"),
                8888
        );

        socket.send(packet);

        byte[] buffer = new byte[256];
        DatagramPacket response = new DatagramPacket(buffer, buffer.length);

        socket.setSoTimeout(timeoutMs);
        socket.receive(response);

        String received = new String(response.getData(), 0, response.getLength());
        String[] parts = received.split(";");

        socket.close();

        return new ServerInfo(parts[1]);
    }
}


package it.polimi.ingsw.am38.client.network.connection;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class UdpDiscoveryClient {

    public static ServerInfo discover(int timeoutMs) throws IOException {
        DatagramSocket socket = new DatagramSocket(8888);
        socket.setSoTimeout(timeoutMs);

        byte[] buffer = new byte[256];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String received = new String(packet.getData(), 0, packet.getLength());

        String[] parts = received.split(";");

        if (!parts[0].equals("MESOS_SERVER")) {
            throw new IOException("Messaggio non valido");
        }

        String ip = parts[1];
        int port = Integer.parseInt(parts[2]);
        String service = parts[3];

        socket.close();

        return new ServerInfo(ip, port, service);
    }
}


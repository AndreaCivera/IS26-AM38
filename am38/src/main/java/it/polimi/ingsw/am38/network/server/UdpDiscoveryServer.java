package it.polimi.ingsw.am38.network.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpDiscoveryServer implements Runnable {

    private final int port = 8888;

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(port)) {

            byte[] buffer = new byte[256];

            while (true) {
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                socket.receive(request);

                String message = new String(request.getData(), 0, request.getLength());

                if (!message.equals("DISCOVER_SERVER")) continue;

                String ip = ServerBootstrap.getLocalIp();
                String response = "MESOS_SERVER;" + ip + ";1099;RMIMesosGames";

                byte[] data = response.getBytes();

                DatagramPacket reply = new DatagramPacket(
                        data,
                        data.length,
                        request.getAddress(),
                        request.getPort()
                );

                socket.send(reply);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

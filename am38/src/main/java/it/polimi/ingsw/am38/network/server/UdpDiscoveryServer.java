package it.polimi.ingsw.am38.network.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpDiscoveryServer implements Runnable {

    private final int port = 8888;

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);

            String ip = ServerBootstrap.getLocalIp();
            String message = "MESOS_SERVER;" + ip + ";1099;RMIMesosGames";

            byte[] buffer = message.getBytes();

            DatagramPacket packet = new DatagramPacket(
                    buffer,
                    buffer.length,
                    InetAddress.getByName("255.255.255.255"),
                    port
            );

            while (true) {
                socket.send(packet);
                Thread.sleep(2000);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

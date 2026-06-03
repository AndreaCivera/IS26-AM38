package it.polimi.ingsw.am38.client.network.connection;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;

public class UdpDiscoveryClient {

    public static ServerInfo discover(int timeoutMs) throws IOException {

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(timeoutMs);

            byte[] request = "DISCOVER_SERVER".getBytes();

            try {
                DatagramPacket packet = new DatagramPacket(
                        request,
                        request.length,
                        InetAddress.getByName("255.255.255.255"),
                        8888
                );
                socket.send(packet);
            } catch (Exception e) {
                e.printStackTrace();
            }

            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                if (!ni.isUp() || ni.isLoopback()) continue;

                for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                    InetAddress broadcast = ia.getBroadcast();

                    if (broadcast != null) {
                        try {
                            DatagramPacket packet = new DatagramPacket(
                                    request,
                                    request.length,
                                    broadcast,
                                    8888
                            );
                            socket.send(packet);
                        } catch (Exception ignored) {}
                    }
                }
            }

            // Ricezione risposta
            byte[] buffer = new byte[256];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);

            try {
                socket.receive(response);
            } catch (SocketTimeoutException e) {
                throw new IOException("Server discovery timeout");
            }

            String received = new String(response.getData(), 0, response.getLength());
            String[] parts = received.split(";");

            if (parts.length < 2) {
                throw new IOException("Invalid response: " + received);
            }

            return new ServerInfo(parts[1]);
        }
    }
}
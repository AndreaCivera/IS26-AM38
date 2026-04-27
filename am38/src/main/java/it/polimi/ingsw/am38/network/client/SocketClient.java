package it.polimi.ingsw.am38.network.client;

import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;


public class SocketClient {
    public static void main(String[] args) {
        try {
            ConfigLoader config = new ConfigLoader("config.properties");
            Socket socket = new Socket(config.getString("server.host"), config.getInt("socket.server.port"));

            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Connesso al server");

            // invio messaggio
            System.out.println("Nuovo messaggio mandatp dal Client");
            out.newLine();
            out.flush();

            System.out.println("HELLO inviato");

            // leggo risposta
            String response = in.readLine();
            System.out.println("Risposta server: " + response);

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

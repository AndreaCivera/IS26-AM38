package it.polimi.ingsw.am38.network.client;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.api.ServerNetwork;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.AddPlayerRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.rmi.Naming;

public class RMIClient {

    public static void main(String[] args) {
        try {
            // 1. Carica configurazione
            ConfigLoader config = new ConfigLoader("config.properties");

            String host = config.getString("server.host");
            int registryPort = config.getInt("rmi.registry.port");
            String service = config.getString("rmi.service.name");

            // 2. Lookup RMI
            String url = "rmi://" + host + ":" +
                    registryPort + "/" + service;

            System.out.println("🔌 Connessione a: " + url);
            ServerNetwork server =
                    (ServerNetwork) Naming.lookup(url);

            // 3. Crea callback client
            ClientCallback callback = new TestClientCallback();

            // 4. Connessione
            server.connect(callback);

            System.out.println("Client connesso correttamente");

        } catch (Exception e) {
            System.err.println("Errore nel client");
            e.printStackTrace();
        }
    }
}
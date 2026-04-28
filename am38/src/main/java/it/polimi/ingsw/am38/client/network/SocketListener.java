package it.polimi.ingsw.am38.client.network;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.io.BufferedReader;
import java.io.ObjectInputStream;

public class SocketListener implements Runnable {

    private final BufferedReader in;
    private final MessageServerQueue handler;
    private final ObjectMapper mapper = new ObjectMapper();

    public SocketListener(BufferedReader in,
                          MessageServerQueue handler) {
        this.in = in;
        this.handler = handler;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String msg;
                while((msg = in.readLine()) != null){
                    try{
                        ServerMessage serverMessage = mapper.readValue(msg, ServerMessage.class);
                        handler.enqueue(serverMessage);

                    } catch (JsonProcessingException e) {
                        System.out.println("Errore nella conversione del formato dei messaggi server");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Connessione TCP persa");
        }
    }
}

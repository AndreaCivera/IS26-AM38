package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;

import java.io.IOException;

public class StartupTui {
    private final InputReader inputReader;

    public StartupTui(InputReader inputReader) {
        this.inputReader = inputReader;
    }

    public ClientLaunchOptions askLaunchOptions() throws IOException {
        while (true) {
            ViewType viewType = askViewType();
            ConnectionProtocol connectionProtocol = askConnectionProtocol();

            if (askConfirmation(viewType, connectionProtocol)) {
                return new ClientLaunchOptions(viewType, connectionProtocol);
            }
            System.out.println("Ok, ripetiamo la configurazione\n");
        }
    }

    public ViewType askViewType() throws IOException {
        while (true) {
            System.out.print("=== MESOS ===\n");
            System.out.println("Scegli interfaccia: ");
            System.out.print("1) CLI\n");
            System.out.print("2) GUI\n");
            System.out.print("> ");

            String input = inputReader.readLine();

            switch (input.trim()) {
                case "1" -> {
                    return ViewType.CLI;
                }
                case "2" -> {
                    return ViewType.GUI;
                }
                default -> System.out.println("Scelta non valida. \n");
            }
        }
    }
    public ConnectionProtocol askConnectionProtocol() throws IOException {
        while (true) {
            System.out.print("=== CONNECTION ===\n");
            System.out.println("Scegli connessione: ");
            System.out.print("1) SOCKET\n");
            System.out.print("2) RMI\n");
            System.out.print("> ");

            String input = inputReader.readLine();
            switch (input.trim()) {
                case "1" -> {
                    return ConnectionProtocol.SOCKET;
                }
                case "2" -> {
                    return ConnectionProtocol.RMI;
                }
                default -> System.out.println("Scelta non valida. \n");
            }
        }
    }
    public  boolean askConfirmation(ViewType viewType, ConnectionProtocol connectionProtocol) throws IOException {
        while (true) {
            System.out.print("=== RIEPILOGO ===");
            System.out.println("Modalità di visualizzazione scelta: " + viewType.name());
            System.out.print("Protocollo di connessione scelto: " + connectionProtocol.name());
            System.out.print("\n Confermi? [y/n] > ");

            String input = inputReader.readLine();

            if(input==null){
                throw new IOException("Input closed");
            }
            switch (input.trim()) {
                case "y","yes","sì","s", "si", "Y", "YES" -> {
                    return true;
                }
                case "n", "no", "NO", "N" -> {
                    return false;
                }
                default -> System.out.println("Scelta non valida. Inserisci y o n\n");
            }
        }
    }
}

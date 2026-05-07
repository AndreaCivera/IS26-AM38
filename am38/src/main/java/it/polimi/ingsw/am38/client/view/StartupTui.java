package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;

import java.io.InputStream;
import java.util.Scanner;

public class StartupTui {
    private final Scanner scanner;

    public StartupTui(InputStream inputStream) {
        scanner = new Scanner(inputStream);
    }

    public ClientLaunchOptions askLaunchOptions() {
        ViewType viewType = askViewType();
        ConnectionProtocol connectionProtocol = askConnectionProtocol();
        return new ClientLaunchOptions(viewType, connectionProtocol);
    }

    public ViewType askViewType() {
        while (true) {
            System.out.print("=== MESOS ===");
            System.out.println("Scegli interfaccia: ");
            System.out.print("1) CLI");
            System.out.print("2) GUI");
            System.out.print("> ");

            String input = scanner.nextLine().trim();

            switch (input) {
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
    public ConnectionProtocol askConnectionProtocol() {
        while (true) {
            System.out.print("=== CONNECTION ===");
            System.out.println("Scegli connessione: ");
            System.out.print("1) SOCKET");
            System.out.print("2) RMI");
            System.out.print("> ");

            String input = scanner.nextLine().trim();
            switch (input) {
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
}

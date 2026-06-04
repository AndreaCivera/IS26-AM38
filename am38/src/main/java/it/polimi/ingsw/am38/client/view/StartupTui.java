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
            System.out.println("Ok, let's repeat the configuration.\n");
        }
    }

    public ViewType askViewType() throws IOException {

        while (true) {

            System.out.print("=== MESOS ===\n");
            System.out.println("Choose interface:");
            System.out.print("1) CLI\n");
            System.out.print("2) GUI\n");
            System.out.print("> ");

            String input = inputReader.readLine();

            if (input == null) {
                throw new IOException("Input closed");
            }

            switch (input.trim()) {

                case "1" -> {
                    return ViewType.CLI;
                }

                case "2" -> {
                    return ViewType.GUI;
                }

                default -> System.out.println("Invalid choice.\n");
            }
        }
    }

    public ConnectionProtocol askConnectionProtocol() throws IOException {

        while (true) {

            System.out.print("=== CONNECTION ===\n");
            System.out.println("Choose connection protocol:");
            System.out.print("1) SOCKET\n");
            System.out.print("2) RMI\n");
            System.out.print("> ");

            String input = inputReader.readLine();

            if (input == null) {
                throw new IOException("Input closed");
            }

            switch (input.trim()) {

                case "1" -> {
                    return ConnectionProtocol.SOCKET;
                }

                case "2" -> {
                    return ConnectionProtocol.RMI;
                }

                default -> System.out.println("Invalid choice.\n");
            }
        }
    }

    public boolean askConfirmation(
            ViewType viewType,
            ConnectionProtocol connectionProtocol
    ) throws IOException {

        while (true) {

            System.out.println("=== SUMMARY ===");
            System.out.println("Selected interface: " + viewType.name());
            System.out.println("Selected connection protocol: " + connectionProtocol.name());
            System.out.print("Confirm? [y/n] > ");

            String input = inputReader.readLine();

            if (input == null) {
                throw new IOException("Input closed");
            }

            switch (input.trim()) {

                case "y", "yes", "Y", "YES" -> {
                    return true;
                }

                case "n", "no", "N", "NO" -> {
                    return false;
                }

                default -> System.out.println("Invalid choice. Enter y or n.\n");
            }
        }
    }
}
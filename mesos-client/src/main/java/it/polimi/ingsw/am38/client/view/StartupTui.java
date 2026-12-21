package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;

import java.io.IOException;

/**
 * Handles the startup configuration flow for the text-based user interface.
 *
 * <p>This class asks the user to choose the client interface type and the network
 * connection protocol. It then shows a summary of the selected options and asks
 * for confirmation before returning the final {@link ClientLaunchOptions}.</p>
 *
 * <p>Input is read through an {@link InputReader}, allowing the startup flow to be
 * independent of the concrete input source.</p>
 */
public class StartupTui {

    private final InputReader inputReader;

    /**
     * Creates a new startup TUI using the specified input reader.
     *
     * @param inputReader the input reader used to read user choices
     */
    public StartupTui(InputReader inputReader) {
        this.inputReader = inputReader;
    }

    /**
     * Asks the user for all launch options and returns them after confirmation.
     *
     * <p>The method repeatedly asks for the interface type and connection protocol
     * until the user confirms the selected configuration.</p>
     *
     * @return the confirmed client launch options
     * @throws IOException if the input stream is closed or an input error occurs
     */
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

    /**
     * Asks the user to choose the client interface type.
     *
     * <p>The method keeps asking until the user enters a valid choice.</p>
     *
     * @return the selected view type
     * @throws IOException if the input stream is closed or an input error occurs
     */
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

    /**
     * Asks the user to choose the network connection protocol.
     *
     * <p>The method keeps asking until the user enters a valid choice.</p>
     *
     * @return the selected connection protocol
     * @throws IOException if the input stream is closed or an input error occurs
     */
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

    /**
     * Shows a summary of the selected launch options and asks the user to confirm them.
     *
     * <p>The method accepts {@code y}, {@code yes}, {@code Y} and {@code YES} as
     * confirmation, and {@code n}, {@code no}, {@code N} and {@code NO} as rejection.
     * Any other input causes the confirmation prompt to be repeated.</p>
     *
     * @param viewType the selected view type
     * @param connectionProtocol the selected connection protocol
     * @return {@code true} if the user confirms the configuration,
     *         {@code false} if the user rejects it
     * @throws IOException if the input stream is closed or an input error occurs
     */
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
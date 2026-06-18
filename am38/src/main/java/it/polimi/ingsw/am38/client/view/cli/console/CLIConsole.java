package it.polimi.ingsw.am38.client.view.cli.console;

/**
 * Provides thread-safe console output utilities for the command-line interface.
 * <p>
 * This class centralizes standard messages, error messages, and prompt printing,
 * ensuring that concurrent prints from different threads do not overlap.
 * </p>
 */
public class CLIConsole {

    /**
     * Lock object used to synchronize console output and prevent overlapping
     * prints from different threads.
     */
    private static final Object LOCK = new Object();

    /**
     * Prints a message to the console in a thread-safe way.
     * <p>
     * Before printing the message, the carriage return character is printed
     * to move the cursor back to the beginning of the current line.
     * </p>
     *
     * @param msg the message to print
     */
    public static void println(String msg) {
        synchronized (LOCK) {
            System.out.print("\r");
            System.out.println(msg);
        }
    }

    /**
     * Prints an error message to the console in a thread-safe way.
     * <p>
     * Before printing the message, the carriage return character is printed
     * to move the cursor back to the beginning of the current line.
     * </p>
     *
     * @param msg the error message to print
     */
    public static void error(String msg) {
        synchronized (LOCK) {
            System.out.print("\r");
            System.out.println(msg);
        }
    }

    /**
     * Prints the command-line prompt after a short delay.
     * <p>
     * The prompt is printed from a separate thread to avoid interfering with
     * other console output operations. Console access is synchronized to prevent
     * overlapping prints.
     * </p>
     */
    public static void prompt() {
        new Thread(() -> {
            try {
                Thread.sleep(35);
            } catch (InterruptedException ignored) {}

            synchronized (LOCK) {
                System.out.print("> ");
            }
        }).start();
    }
}
package it.polimi.ingsw.am38.client.view.cli.console;

public class CLIConsole {

    // Used to avoid overlapping prints from different threads.
    private static final Object LOCK = new Object();

    public static void println(String msg) {
        synchronized (LOCK) {
            System.out.print("\r");
            System.out.println(msg);
        }
    }

    public static void error(String msg) {
        synchronized (LOCK) {
            System.out.print("\r");
            System.out.println(msg);
        }
    }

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
package ui;

public class ConsoleHelper {
    public static final String RESET = "\u001B[0m";

    public static final String HEADER = "\u001B[36;1m"; // cyan bold
    public static final String LABEL = "\u001B[32;1m"; // green bold
    public static final String VALUE = "\u001B[34m"; // blue
    public static final String WARNING = "\u001B[31;1m"; // red bold

    // Optionals
    public static final String GRAY = "\u001B[0;37m";
    public static final String YELLOW = "\u001B[1;33m";
    public static final String MAGENTA = "\u001B[1;35m";

    public static final void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
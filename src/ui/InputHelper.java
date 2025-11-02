package ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import language.LanguageManager;

public class InputHelper {

    private final Scanner scanner;
    private final LanguageManager languageManager;

    public InputHelper(Scanner scanner, LanguageManager languageManager) {
        this.scanner = scanner;
        this.languageManager = languageManager;
    }

    private void printLabelValue(String labelKey, String value) {
        System.out.println(ConsoleHelper.LABEL + languageManager.get(labelKey) + ConsoleHelper.RESET
                + ConsoleHelper.VALUE + value
                + ConsoleHelper.RESET);
    }

    public void printContactInfo() {
        ConsoleHelper.clearConsole();
        System.out.println(ConsoleHelper.HEADER + languageManager.get("input.contactInfo.title") + ConsoleHelper.RESET);

        printLabelValue("input.contactInfo.name", "Gymrats");
        printLabelValue("input.contactInfo.email", "gymrats$ixnine@gmail.com");
        printLabelValue("input.contactInfo.phone", "06 12345678");
        printLabelValue("input.contactInfo.openingTimes", languageManager.get("input.contactInfo.hours"));
        System.out.println(
                ConsoleHelper.HEADER + languageManager.get("input.contactInfo.separator") + ConsoleHelper.RESET);
        System.out.println();
    }

    public void printUserInfo(String name, int age, String gender, double height, double weight) {
        System.out.println();
        System.out.println(ConsoleHelper.HEADER + languageManager.get("input.userInfo.title") + ConsoleHelper.RESET);
        System.out.println();

        printLabelValue("input.userInfo.name", name);
        printLabelValue("input.userInfo.age", String.valueOf(age));
        printLabelValue("input.userInfo.gender", gender);
        printLabelValue("input.userInfo.height", height + languageManager.get("input.userInfo.cm"));
        printLabelValue("input.userInfo.weight", weight + languageManager.get("input.userInfo.kg"));
        System.out.println();
        System.out.println(ConsoleHelper.HEADER + "================" + ConsoleHelper.RESET);
    }

    // method to always give user option for contact info
    // Class<T> for universal value type compatibility
    private boolean handleTypedCommand(String input) {
        if (input.equalsIgnoreCase(languageManager.get("input.command.word.contact"))) {
            printContactInfo();
            waitForEnter(languageManager.get("prompt.pressEnter"));
            return true;
        }
        if (input.equalsIgnoreCase(languageManager.get("input.command.word.exit"))) {
            System.out.println(languageManager.get("input.command.goodbye"));
            System.exit(0);
        }
        if (input.equalsIgnoreCase(languageManager.get("input.command.word.help"))) {
            System.out.println(languageManager.get("input.command.help"));
            waitForEnter(languageManager.get("prompt.pressEnter"));

            return true;
        }
        return false;
    }

    private <T> T getInput(String prompt, Class<T> type) {
        while (true) {
            System.out.printf(prompt);
            String input = scanner.nextLine().trim();
            if (handleTypedCommand(input))
                continue;
            try {
                if (type == String.class)
                    return type.cast(input);
                if (type == Integer.class)
                    return type.cast(Integer.parseInt(input));
                if (type == Double.class)
                    return type.cast(Double.parseDouble(input));
            } catch (NumberFormatException e) {
                System.out.println(
                        ConsoleHelper.WARNING + languageManager.get("input.command.invalid") + ConsoleHelper.RESET);
            }
        }
    }

    public String getStringText(String prompt) {
        while (true) {
            String text = getInput(prompt, String.class);
            if (!text.isEmpty())
                return text;
            System.out.printf(ConsoleHelper.WARNING + languageManager.get("input.command.empty") + ConsoleHelper.RESET);
        }
    }

    public int getIntValue(String prompt, int min, int max) {
        while (true) {
            int value = getInput(prompt, Integer.class);
            if (value >= min && value <= max)
                return value;
            System.out.printf(languageManager.get("input.command.valueBetween"), ConsoleHelper.WARNING, min, max,
                    ConsoleHelper.RESET);
        }
    }

    public double getDoubleValue(String prompt, double min, double max) {
        while (true) {
            double value = getInput(prompt, Double.class);
            if (value >= min && value <= max)
                return value;
            System.out.printf(languageManager.get("input.command.valueBetween"), ConsoleHelper.WARNING, min, max,
                    ConsoleHelper.RESET);
        }
    }

    public void waitForEnter(String prompt) {
        System.out.printf(prompt);
        boolean waiting = true;

        while (waiting) {
            String input = scanner.nextLine().trim();
            if (handleTypedCommand(input))
                continue;
            else
                waiting = false;
        }
    }

    public boolean getYesNo(String prompt) {
        while (true) {
            String input = getStringText(prompt + languageManager.get("input.prompt.yesNoSuffix"));
            if (input.equalsIgnoreCase(languageManager.get("input.command.word.yes"))) {
                return true;
            } else if (input.equalsIgnoreCase(languageManager.get("input.command.word.no"))) {
                return false;
            } else {
                System.out.println(languageManager.get("input.command.invalidYN"));
            }
        }
    }

    public LocalDate getDate(String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        while (true) {
            String input = getStringText(prompt + languageManager.get("input.prompt.dateFormat")).trim();
            try {
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.out.println(
                        ConsoleHelper.WARNING + languageManager.get("input.command.invalidDate") + ConsoleHelper.RESET);
            }
        }
    }

    private void handleInstantCommand(Terminal terminal) throws IOException {
        LineReader reader = LineReaderBuilder.builder().terminal(terminal).build();
        String command = reader.readLine("\nType command (help, contact, exit): ").trim();
        handleTypedCommand(command);
    }

    public String getMenuStroke(String prompt, Set<String> validKeys, boolean infoBoolean) {
        System.out.print(prompt);
        boolean running = true;
        String result = "";
        try (Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .jna(false)
                .build()) {

            while (running) {
                String key = readKey(terminal);

                if (key.equals("i")) {
                    handleInstantCommand(terminal);
                    infoBoolean = true;
                    return "";
                } else if (validKeys.contains(key)) {
                    result = key;
                    running = false;
                } else {
                    System.out.print(ConsoleHelper.WARNING
                            + "\nInvalid key. Press one of: " + validKeys
                            + ConsoleHelper.RESET + "\n" + prompt);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
        return result;
    }

    public int getMenuNumber(String prompt, int min, int max) {
        System.out.print(prompt);
        boolean running = true;
        int result = min;
        try (Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .jna(false)
                .build()) {

            while (running) {
                int ch = terminal.reader().read(); // instant key read
                char c = (char) ch;

                if (Character.toLowerCase(c) == 'i') {
                    handleInstantCommand(terminal);
                    continue;
                } else if (Character.isDigit(c)) {
                    int value = Character.getNumericValue(c);

                    if (value >= min && value <= max) {
                        System.out.println(value);
                        result = value;
                        running = false;
                    } else {
                        System.out.printf(
                                ConsoleHelper.WARNING +
                                        "\nInvalid number. Choose between %d and %d.\n" +
                                        ConsoleHelper.RESET,
                                min, max);
                        System.out.print(prompt);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return min;
        }
        return result;
    }

    private String readKey(Terminal terminal) throws IOException {
        int first = terminal.reader().read();
        if (first == 27) { // ESC
            terminal.reader().read(); // '['
            int code = terminal.reader().read();
            switch (code) {
                case 'A':
                    return "UP";
                case 'B':
                    return "DOWN";
                case 'C':
                    return "RIGHT";
                case 'D':
                    return "LEFT";
                default:
                    return "ESC";
            }
        } else {
            return String.valueOf(Character.toLowerCase((char) first));
        }
    }
}
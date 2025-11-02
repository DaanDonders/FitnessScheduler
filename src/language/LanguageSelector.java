package language;

import java.util.Scanner;

public class LanguageSelector {
    private final Scanner scanner;

    public LanguageSelector(Scanner scanner) {
        this.scanner = scanner;
    }

    public LanguageManager selectLanguage() {
        System.out.println("Select language: ");
        System.out.println("1. English");
        System.out.println("2. Nederlands");

        boolean chosenLanguage = false;

        while (!chosenLanguage) {
            System.out.printf("Enter choice: ");
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine();
                switch (choice) {
                    case 1:
                        return new LanguageManager("en");
                    case 2:
                        return new LanguageManager("nl");
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } else {
                System.out.println("Invalid input. Please enter a number.");

                scanner.nextLine();
            }
        }
        return null;
    }
}

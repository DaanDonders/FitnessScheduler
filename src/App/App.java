package App;

import java.util.*;

import language.LanguageManager;
import language.LanguageSelector;
import ui.ConsoleHelper;
import utils.UserSetupHelper;

public class App {
    static {
        System.err.close();
        System.setErr(System.out);
    }

    public static void main(String[] args) {

        ConsoleHelper.clearConsole();

        Scanner scanner = new Scanner(System.in);
        LanguageSelector languageSelector = new LanguageSelector(scanner);
        LanguageManager languageManager = languageSelector.selectLanguage();

        Factory factory = new Factory(scanner, languageManager);

        // UserSetupHelper userSetupHelper = factory.getUserSetupHelper();
        // userSetupHelper.collectUserInfo();

        try {
            AppFlow appFlow = factory.createAppFlow();
            appFlow.showMainMenu();
        } finally {
            factory.shutDown();
        }
    }
}

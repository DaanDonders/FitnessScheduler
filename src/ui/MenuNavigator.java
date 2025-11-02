package ui;

import language.LanguageManager;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class MenuNavigator {
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;

    public MenuNavigator(LanguageManager languageManager, InputHelper inputHelper) {
        this.languageManager = languageManager;
        this.inputHelper = inputHelper;
    }

    public void runMenuNavigator(Map<String, Runnable> actions, String menuPromptkey, Runnable display) {
        AtomicBoolean exitFlag = new AtomicBoolean(false);

        while (!exitFlag.get()) {
            if (display != null)
                display.run();
            String menuPrompt = languageManager.get(menuPromptkey);
            int placeholderCount = menuPrompt.split("%s", -1).length - 1;

            Object[] colorArgs = new Object[placeholderCount];
            for (int i = 0; i < placeholderCount; i++) {
                if (i % 2 == 0)
                    colorArgs[i] = ConsoleHelper.LABEL;
                else
                    colorArgs[i] = ConsoleHelper.RESET;
            }
            String formattedPrompt = String.format(
                    ConsoleHelper.GRAY + menuPrompt, colorArgs);

            boolean infoBoolean = false;
            String input = inputHelper
                    .getMenuStroke(formattedPrompt, actions.keySet(), infoBoolean);
            if (input.isEmpty())
                continue;

            Runnable action = actions.get(input);
            if (action != null) {
                action.run();
            } else {
                System.out.printf(
                        ConsoleHelper.WARNING + languageManager.get("prompt.invalidChoice") + ConsoleHelper.RESET);
                inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
            }
            if (actions.containsKey(languageManager.get("menu.exit.key"))
                    && input.equals(languageManager.get("menu.exit.key"))) {
                exitFlag.set(true);
            }
        }
    }

    public Map<String, Runnable> createMenuActions(List<String> keys, List<Runnable> actions) {
        if (keys.size() != actions.size()) {
            throw new IllegalArgumentException("Keys and actions lists must have the same size");
        }

        Map<String, Runnable> actionMap = new LinkedHashMap<>();
        for (int i = 0; i < keys.size(); i++) {
            actionMap.put(keys.get(i), actions.get(i));
        }
        return actionMap;
    }

    public String buildMenu(String title, List<String> options) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("%n%s=== %s === %s%n", ConsoleHelper.HEADER, title, ConsoleHelper.RESET));
        for (int i = 0; i < options.size(); i++) {
            sb.append(String.format("%s%d%s. %s%s%n", ConsoleHelper.LABEL, i + 1, ConsoleHelper.RESET,
                    ConsoleHelper.VALUE, options.get(i), ConsoleHelper.RESET));
        }
        sb.append(ConsoleHelper.LABEL + languageManager.get("prompt.enterChoice") + ConsoleHelper.RESET);
        return sb.toString();
    }

    public void showMenu(String title, List<String> options, List<MenuAction> actions, Set<Integer> exitOptions) {
        boolean exit = false;

        while (!exit) {
            ConsoleHelper.clearConsole();
            int choice = inputHelper.getMenuNumber(buildMenu(title, options), 1, options.size());

            if (exitOptions.contains(choice)) {
                exit = true;
            } else {
                actions.get(choice - 1).run();
            }
        }
    }

    public void exitAction() {
    }
}
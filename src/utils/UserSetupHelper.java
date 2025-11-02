package utils;

import language.LanguageManager;
import objectModel.UserInfo;
import ui.ConsoleHelper;
import ui.InputHelper;

public class UserSetupHelper {
    private final InputHelper inputHelper;
    private final LanguageManager languageManager;

    public UserSetupHelper(InputHelper inputHelper, LanguageManager languageManager) {
        this.inputHelper = inputHelper;
        this.languageManager = languageManager;
    }

    public UserInfo collectUserInfo() {
        String name = "";
        int age = 0;
        int genderSelection = 0;
        String gender = "";
        double height = 0;
        double weight = 0;
        boolean check = false;

        while (!check) {
            if (name.isEmpty())
                name = inputHelper.getStringText(languageManager.get("prompt.enterName"));
            if (age == 0)
                age = inputHelper.getIntValue(languageManager.get("prompt.enterAge"), 1, 120);
            if (genderSelection == 0)
                genderSelection = inputHelper.getIntValue(languageManager.get("prompt.selectGender"),
                        1, 3);
            if (height == 0)
                height = inputHelper.getDoubleValue(languageManager.get("prompt.enterHeight"), 50.0, 250.0);
            if (weight == 0)
                weight = inputHelper.getDoubleValue(languageManager.get("prompt.enterWeight"), 25.0, 300.0);

            switch (genderSelection) {
                case 1:
                    gender = languageManager.get("gender.male");
                    break;
                case 2:
                    gender = languageManager.get("gender.female");
                    break;
                case 3:
                    gender = languageManager.get("gender.other");
                    break;
                default:
                    gender = languageManager.get("gender.unspecified");
                    break;
            }

            inputHelper.printUserInfo(name, age, gender, height, weight);
            String choice = inputHelper.getStringText(
                    languageManager.get("prompt.confirmOrEdit"));

            if (choice.equalsIgnoreCase(languageManager.get("input.command.word.yes"))) {
                check = true;
            } else {
                switch (choice) {
                    case "1":
                        name = "";
                        break;
                    case "2":
                        age = 0;
                        break;
                    case "3":
                        genderSelection = 0;
                        break;
                    case "4":
                        height = 0;
                        break;
                    case "5":
                        weight = 0;
                        break;
                    default:
                        System.out.printf(ConsoleHelper.WARNING + languageManager.get("error.invalidChoice") +
                                ConsoleHelper.WARNING);
                }
            }
        }
        return new UserInfo(name, age, gender, height, weight);
    }
}
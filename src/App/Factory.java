package App;

import java.util.Scanner;

import language.LanguageManager;
import parser.ExerciseDataParser;
import parser.RoutineDataParser;
import parser.ScheduleParser;
import ui.InputHelper;
import ui.MenuNavigator;
import utils.UserSetupHelper;
import utils.ExerciseHelper;
import utils.MuscleHelper;
import utils.RoutineHelper;
import utils.ScheduleHelper;

public class Factory {
    private final Scanner scanner;
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;
    private final UserSetupHelper userSetupHelper;
    private final MuscleHelper muscleHelper;
    private final MenuNavigator menuNavigator;
    private final ExerciseHelper exerciseHelper;
    private final RoutineHelper routineHelper;
    private final ScheduleHelper scheduleHelper;

    public Factory(Scanner scanner, LanguageManager languageManager) {
        this.scanner = scanner;
        this.languageManager = languageManager;
        this.inputHelper = new InputHelper(scanner, languageManager);
        this.userSetupHelper = new UserSetupHelper(inputHelper, languageManager);
        this.muscleHelper = new MuscleHelper(languageManager, inputHelper);
        this.menuNavigator = new MenuNavigator(languageManager, inputHelper);

        // Parsers
        final ExerciseDataParser exerciseDataParser = new ExerciseDataParser("data/Exercises.json");
        this.exerciseHelper = new ExerciseHelper(languageManager, inputHelper, menuNavigator, muscleHelper,
                exerciseDataParser);

        final ScheduleParser scheduleParser = new ScheduleParser("data/Schedule.json");
        this.scheduleHelper = new ScheduleHelper(languageManager, inputHelper, scheduleParser);

        final RoutineDataParser routineDataParser = new RoutineDataParser(exerciseHelper, "data/Routines.json");
        this.routineHelper = new RoutineHelper(languageManager, exerciseHelper, muscleHelper, scheduleHelper,
                inputHelper, menuNavigator, routineDataParser);

    }

    public AppFlow createAppFlow() {
        return new AppFlow(languageManager, inputHelper, menuNavigator, routineHelper, scheduleHelper, exerciseHelper);
    }

    public void shutDown() {
        scheduleHelper.saveSchedule();
        routineHelper.saveRoutines();
        scanner.close();
    }

    // getters
    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    public InputHelper getInputHelper() {
        return inputHelper;
    }

    public UserSetupHelper getUserSetupHelper() {
        return userSetupHelper;
    }

    public MuscleHelper getMuscleHelper() {
        return muscleHelper;
    }

    public ExerciseHelper getExerciseHelper() {
        return exerciseHelper;
    }

    public ScheduleHelper getScheduleHelper() {
        return scheduleHelper;
    }

    public RoutineHelper getRoutineHelper() {
        return routineHelper;
    }
}

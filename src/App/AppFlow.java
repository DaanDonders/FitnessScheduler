package App;

import java.util.Set;

import language.LanguageManager;

import java.util.List;
import java.util.Map;

import objectModel.ScheduledWorkout;
import objectModel.Routine;
import ui.ConsoleHelper;
import ui.InputHelper;
import ui.MenuAction;
import ui.MenuNavigator;
import utils.ExerciseHelper;
import utils.RoutineHelper;
import utils.ScheduleHelper;

public class AppFlow {
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;
    private final MenuNavigator menuNavigator;
    private final RoutineHelper routineHelper;
    private final ScheduleHelper scheduleHelper;
    private final ExerciseHelper exerciseHelper;

    public AppFlow(LanguageManager languageManager, InputHelper inputHelper, MenuNavigator menuNavigator,
            RoutineHelper routineHelper, ScheduleHelper scheduleHelper,
            ExerciseHelper exerciseHelper) {
        this.languageManager = languageManager;
        this.inputHelper = inputHelper;
        this.menuNavigator = menuNavigator;
        this.routineHelper = routineHelper;
        this.scheduleHelper = scheduleHelper;
        this.exerciseHelper = exerciseHelper;
    }

    public void showMainMenu() {
        List<MenuAction> actions = List.<MenuAction>of(
                this::viewExercises,
                routineHelper::myRoutines,
                this::agendaMenu,
                this::liveWorkoutHelp,
                this::myStatistics,
                this::showSettingsMenu,
                () -> {
                });

        menuNavigator.showMenu(languageManager.get("menu.main.title"),
                List.of(languageManager.get("menu.main.option.exercises"),
                        languageManager.get("menu.main.option.routines"),
                        languageManager.get("menu.main.option.schedule"),
                        languageManager.get("menu.main.option.liveWorkout"),
                        languageManager.get("menu.main.option.statistics"),
                        languageManager.get("menu.main.option.settings"),
                        languageManager.get("menu.main.option.exit")),
                actions,
                Set.of(7));
    }

    public void viewExercises() {
        List<MenuAction> actions = List.<MenuAction>of(
                exerciseHelper::filterPrimary,
                exerciseHelper::filterSecondary,
                exerciseHelper::filterEither,
                exerciseHelper::viewAllExercises,
                () -> {
                });

        menuNavigator.showMenu(languageManager.get("menu.exercise.title"),
                List.of(languageManager.get("menu.exercise.option.filterPrimary"),
                        languageManager.get("menu.exercise.option.filterSecondary"),
                        languageManager.get("menu.exercise.option.filterEither"),
                        languageManager.get("menu.exercise.option.viewAll"),
                        languageManager.get("menu.exercise.option.return")),
                actions,
                Set.of(5));
    }

    public void agendaMenu() {
        List<String> keys = List.of(languageManager.get("agenda.nextWeek.key"),
                languageManager.get("agenda.previousWeek.key"),
                languageManager.get("agenda.today.key"), languageManager.get("agenda.viewRoutine.key"),
                languageManager.get("agenda.addRoutine.key"), languageManager.get("agenda.delete.key"),
                languageManager.get("agenda.complete.key"), languageManager.get("agenda.exit.key"));

        List<Runnable> actions = List.of(scheduleHelper::nextWeek, scheduleHelper::previousWeek,
                scheduleHelper::currentWeek, this::viewRoutineDetails, this::addRoutineToScheduleAction,
                scheduleHelper::deleteWorkout, this::completeWorkoutAndIncrementTimesUsed, menuNavigator::exitAction);

        Map<String, Runnable> agendaActions = menuNavigator.createMenuActions(keys, actions);

        menuNavigator.runMenuNavigator(agendaActions, "menu.agenda.navigate", () -> {
            ConsoleHelper.clearConsole();
            scheduleHelper.displayCurrentWeek(scheduleHelper.getCurrentWeekStart());
        });
    }

    private void completeWorkoutAndIncrementTimesUsed() {
        ScheduledWorkout completed = scheduleHelper.markWorkoutComplete();
        if (completed != null) {
            Routine routine = routineHelper.getRoutineByName(completed.getName());
            if (routine != null)
                routine.incrementTimesUsed();
        }
    }

    private void addRoutineToScheduleAction() {
        routineHelper.myRoutinesDiagram(routineHelper.getRoutines());
        Routine selectedRoutine = routineHelper.selectRoutineFromList(routineHelper.getRoutines());
        if (selectedRoutine != null)
            scheduleHelper.addToSchedule(selectedRoutine);
    }

    private void viewRoutineDetails() {
        ScheduledWorkout selected = scheduleHelper.selectWorkout();
        if (selected != null) {
            Routine r = routineHelper.getRoutineByName(selected.getName());
            if (r != null)
                routineHelper.routinePrinter(r);
            else
                System.out.println(languageManager.get("routine.details.notFound"));
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));

        }
    }

    private void myStatistics() {
        System.out.println(languageManager.get("stub.myStatistics"));
    }

    private void showSettingsMenu() {
        System.out.println(languageManager.get("stub.settingsMenu"));
    }

    private void liveWorkoutHelp() {
        System.out.println(languageManager.get("stub.liveWorkout"));
    }
}

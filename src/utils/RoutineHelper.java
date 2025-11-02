package utils;

import java.util.*;

import language.LanguageManager;
import objectModel.Exercise;
import objectModel.Routine;
import parser.RoutineDataParser;
import ui.ConsoleHelper;
import ui.InputHelper;
import ui.MenuNavigator;

public class RoutineHelper {
    private final LanguageManager languageManager;
    private final ExerciseHelper exerciseHelper;
    private final MuscleHelper muscleHelper;
    private final ScheduleHelper scheduleHelper;
    private final InputHelper inputHelper;
    private final MenuNavigator menuNavigator;
    private final RoutineDataParser routineDataParser;

    private final List<Routine> routines = new ArrayList<>();
    private final List<String> muscleGroups;
    private final Map<String, Set<String>> muscleMatrix;

    public RoutineHelper(LanguageManager languageManager, ExerciseHelper exerciseHelper, MuscleHelper muscleHelper,
            ScheduleHelper scheduleHelper,
            InputHelper inputHelper, MenuNavigator menuNavigator, RoutineDataParser routineDataParser) {
        this.languageManager = languageManager;
        this.exerciseHelper = exerciseHelper;
        this.muscleHelper = muscleHelper;
        this.scheduleHelper = scheduleHelper;
        this.inputHelper = inputHelper;
        this.menuNavigator = menuNavigator;
        this.routineDataParser = routineDataParser;

        this.muscleGroups = muscleHelper.getMuscleGroups();
        this.muscleMatrix = muscleHelper.buildMatrix();

        loadRoutines();
    }

    public void addRoutine(Routine routine) {
        routines.add(routine);
    }

    public List<Routine> getRoutines() {
        return Collections.unmodifiableList(routines);
    }

    public void loadRoutines() {
        routines.addAll(routineDataParser.parseRoutines());
    }

    public void saveRoutines() {
        routineDataParser.saveRoutines(routines);

    }

    public Routine getRoutineByName(String name) {
        if (name == null)
            return null;
        for (Routine r : routines) {
            if (r.getName().equalsIgnoreCase(name))
                return r;
        }
        return null;
    }

    public List<Exercise> selectExercisesForRoutine() {
        List<Exercise> selectedExercises = new ArrayList<>();
        while (selectedExercises.isEmpty()) {
            boolean choice = inputHelper.getYesNo(
                    languageManager.get("routine.prompt.noExercises"));
            if (!choice) {
                System.out.println(languageManager.get("routine.message.noExercises"));
                return Collections.emptyList();
            }
            selectedExercises.addAll(exerciseHelper.getAllExercises());
        }
        exerciseHelper.printExercises(selectedExercises);
        List<Exercise> chosenForRoutine = exerciseHelper.selectExercisesFromList(
                selectedExercises);
        if (chosenForRoutine.isEmpty()) {
            System.out.println(languageManager.get("routine.message.noExercises"));
        }
        return chosenForRoutine;
    }

    public void buildRoutine() {
        List<Exercise> exercises = selectExercisesForRoutine();
        if (exercises.isEmpty()) {
            inputHelper.waitForEnter(languageManager.get("routine.message.pressEnter"));
            return;
        }
        String name = inputHelper.getStringText(languageManager.get("routine.prompt.name"));
        String description = inputHelper.getStringText(languageManager.get("routine.prompt.description"));
        int difficulty = 0;
        int timesUsed = 0;
        Routine routine = new Routine(name, exercises, description, difficulty, timesUsed);
        addRoutine(routine);
        routinePrinter(routine);
        inputHelper.waitForEnter(languageManager.get("routine.message.created"));
    }

    private void editRoutine(Routine routine) {
        System.out.println(
                ConsoleHelper.YELLOW + languageManager.get("routine.prompt.editChoice") + ConsoleHelper.RESET);
        Map<String, Runnable> editActions = new HashMap<>();
        editActions.put(languageManager.get("routine.edit.key.name"),
                () -> routine.setRoutineName(inputHelper.getStringText("Enter new name: ")));
        editActions.put(languageManager.get("routine.edit.key.description"),
                () -> routine.setDescription(inputHelper.getStringText("Enter new description: ")));
        editActions.put(languageManager.get("routine.edit.key.difficulty"),
                () -> routine.setDifficulty(inputHelper.getIntValue("Enter new difficulty (1-5): ", 1, 5)));
        editActions.put(languageManager.get("routine.edit.key.timesUsed"), () -> routine.setTimesUsed(inputHelper
                .getIntValue("Enter new times used (0 or more): ", 0, Integer.MAX_VALUE)));
        editActions.put(languageManager.get("routine.edit.key.exercises"), () -> {
            List<Exercise> newExercises = selectExercisesForRoutine();
            if (!newExercises.isEmpty()) {
                routine.setExercises(newExercises);
                System.out.println("Exercises updated.");
            } else {
                System.out.println("No changes made to exercises.");
            }
        });
        editActions.put(languageManager.get("routine.edit.key.exit"), () -> {
        });

        menuNavigator.runMenuNavigator(editActions, "menu.routine.editNavigate", () -> routinePrinter(routine));

        System.out.println(languageManager.get("routine.message.updated"));
    }

    public void routinePrinter(Routine routine) {
        System.out.printf(ConsoleHelper.HEADER + languageManager.get("routine.header.details") + ConsoleHelper.RESET);
        System.out.printf(languageManager.get("routine.label.name"), ConsoleHelper.MAGENTA, ConsoleHelper.RESET,
                ConsoleHelper.GRAY,
                routine.getName(), ConsoleHelper.RESET);
        System.out.printf(languageManager.get("routine.label.description"), ConsoleHelper.MAGENTA, ConsoleHelper.RESET,
                ConsoleHelper.GRAY,
                routine.getDescription(), ConsoleHelper.RESET);
        System.out.printf(languageManager.get("routine.label.difficulty"), ConsoleHelper.MAGENTA, ConsoleHelper.RESET,
                ConsoleHelper.GRAY,
                routine.getDifficulty(), ConsoleHelper.RESET);
        System.out.printf(languageManager.get("routine.label.timesUsed"), ConsoleHelper.MAGENTA, ConsoleHelper.RESET,
                ConsoleHelper.GRAY,
                routine.getTimesUsed(), ConsoleHelper.RESET);

        System.out.println(languageManager.get("routine.label.exercises"));
        List<Exercise> exercises = routine.getExercises();
        for (int i = 0; i < exercises.size(); i++) {
            Exercise e = exercises.get(i);
            System.out.printf(languageManager.get("routine.label.exerciseInfo"), i + 1, e.getExerciseName(),
                    e.getPrimaryMuscle(), e.getSecondaryMuscles(), e.getEquipment());
        }
    }

    public Routine selectRoutineFromList(List<Routine> routineList) {
        if (routineList.isEmpty()) {
            System.out.println(languageManager.get("routine.message.noRoutines"));
            return null;
        }
        int choice = inputHelper.getIntValue(languageManager.get("routine.prompt.enterNumber"), 1, routineList.size());
        return routineList.get(choice - 1);
    }

    private void showRoutineMenu(List<Routine> routineList, String menuPromptKey, Map<String, Runnable> actions) {
        menuNavigator.runMenuNavigator(actions, menuPromptKey, () -> {
            ConsoleHelper.clearConsole();
            myRoutinesDiagram(routineList);
        });
    }

    private void viewRoutineAction() {
        int index = inputHelper.getIntValue(languageManager.get("routine.prompt.routineNumber"), 1,
                routines.size());
        routinePrinter(routines.get(index - 1));
    }

    private void editRoutineAction() {
        int index = inputHelper.getIntValue(languageManager.get("routine.prompt.routineNumber"), 1,
                routines.size());
        editRoutine(routines.get(index - 1));
    }

    private void addRoutineToScheduleAction() {
        Routine selectedRoutine = selectRoutineFromList(routines);
        if (selectedRoutine != null) {
            scheduleHelper.addToSchedule(selectedRoutine);
        }
    }

    public void myRoutines() {
        List<String> keys = List.of(languageManager.get("routine.view.key"), languageManager.get("routine.edit.key"),
                languageManager.get("routine.build.key"), languageManager.get("routine.addSchedule.key"),
                languageManager.get("routine.suggested.key"), languageManager.get("routine.exit.key"));

        List<Runnable> actions = List.of(this::viewRoutineAction, this::editRoutineAction, this::buildRoutine,
                this::addRoutineToScheduleAction, this::suggestedRoutines, menuNavigator::exitAction);

        Map<String, Runnable> menuActions = menuNavigator.createMenuActions(keys, actions);

        showRoutineMenu(routines, "menu.routine.navigate", menuActions);
    }

    public void myRoutinesDiagram(List<Routine> myRoutines) {
        if (myRoutines.isEmpty()) {
            System.out.println(languageManager.get("routine.message.noRoutinesCreated"));
            return;
        }

        int boxWidth = 30;
        int routinesPerRow = 5;

        for (int start = 0; start < myRoutines.size(); start += routinesPerRow) {
            int end = Math.min(start + routinesPerRow, myRoutines.size());
            List<Routine> rowRoutines = myRoutines.subList(start, end);

            int maxLines = 4;
            for (Routine r : rowRoutines) {
                int lines = r.getExercises().size() + 4;
                if (lines > maxLines) {
                    maxLines = lines;
                }
            }

            for (int line = 0; line < maxLines + 2; line++) {
                for (Routine r : rowRoutines) {
                    String text = "";
                    if (line == 0) {
                        text = "┌" + "─".repeat(boxWidth) + "┐";
                    } else if (line == 1) {
                        text = String.format("| %-28s |", r.getName());
                    } else if (line == 2) {
                        text = String.format("| D:%-2d T:%-4d %-16s |", r.getDifficulty(), r.getTimesUsed(), "");
                    } else if (line == 3) {
                        String description = r.getDescription();
                        if (description.length() > boxWidth - 3)
                            description = description.substring(0, boxWidth - 3);
                        text = String.format("| %s%-28s%s |", ConsoleHelper.MAGENTA, description, ConsoleHelper.RESET);
                    } else if (line >= 4 && line < r.getExercises().size() + 4) {
                        Exercise e = r.getExercises().get(line - 4);
                        String name = e.getExerciseName();
                        if (name.length() > boxWidth)
                            name = name.substring(0, boxWidth - 5);
                        text = String.format("| %-28s |", name);
                    } else {
                        text = String.format("| %-28s |", "");
                    }

                    System.out.print(text + " ");
                }
                System.out.println();
            }
            for (int i = 0; i < rowRoutines.size(); i++) {
                System.out.print("└" + "─".repeat(boxWidth) + "┘ ");
            }
            System.out.printf("%n");
        }
    }

    private List<String> muscleSelector() {
        System.out.println(
                languageManager.get("routine.prompt.selectMuscles"));
        List<String> selectedMuscles = muscleHelper.selectMuscleGroups(muscleGroups, muscleMatrix, false, 2);
        if (selectedMuscles.isEmpty()) {
            if (inputHelper.getYesNo(languageManager.get("routine.message.noMusclesSelected"))) {
                return null;
            }
        }
        return selectedMuscles;
    }

    private List<Routine> routineCalculator(List<String> selectedMuscles) {
        Map<Routine, Integer> routineScores = new HashMap<>();
        for (Routine r : routines) {
            int compatibilityScore = 0;
            for (Exercise e : r.getExercises()) {
                if (selectedMuscles.contains(e.getPrimaryMuscle())) {
                    compatibilityScore += 2; // Primary muscle match
                }
                for (String secondary : e.getSecondaryMuscles()) {
                    if (selectedMuscles.contains(secondary)) {
                        compatibilityScore += 1; // Secondary muscle match
                    }
                }
            }
            routineScores.put(r, compatibilityScore);
        }
        List<Routine> sortedRoutines = new ArrayList<>(routineScores.keySet());
        sortedRoutines.sort((r1, r2) -> routineScores.get(r2) - routineScores.get(r1));
        List<Routine> suggestedRoutines = new ArrayList<>();
        for (Routine r : sortedRoutines) {
            int score = routineScores.get(r);
            if (score > 0) {
                suggestedRoutines.add(r);
            }
        }
        return suggestedRoutines;
    }

    private void suggestedRoutines() {
        List<String> selectedMuscles = null;

        while (selectedMuscles == null || selectedMuscles.isEmpty()) {
            selectedMuscles = muscleSelector();
            if (selectedMuscles == null)
                return;
        }
        List<Routine> suggestedRoutines = routineCalculator(selectedMuscles);

        List<String> keys = List.of(languageManager.get("routine.view.key"), languageManager.get("routine.edit.key"),
                languageManager.get("routine.build.key"), languageManager.get("routine.addSchedule.key"),
                languageManager.get("routine.exit.key"));

        List<Runnable> actions = List.of(this::viewRoutineAction, this::editRoutineAction, this::buildRoutine,
                this::addRoutineToScheduleAction, menuNavigator::exitAction);

        Map<String, Runnable> menuActions = menuNavigator.createMenuActions(keys, actions);
        showRoutineMenu(suggestedRoutines, "menu.routine.suggested.navigate", menuActions);
    }
}

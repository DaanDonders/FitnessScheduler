package utils;

import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import language.LanguageManager;
import objectModel.Exercise;
import parser.ExerciseDataParser;
import ui.ConsoleHelper;
import ui.InputHelper;
import ui.MenuNavigator;

import java.util.HashSet;

public class ExerciseHelper {
    private final List<Exercise> exercises = new ArrayList<>();
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;
    private final MenuNavigator menuNavigator;
    private final MuscleHelper muscleHelper;
    private final ExerciseDataParser exerciseDataParser;

    public ExerciseHelper(LanguageManager languageManager, InputHelper inputHelper, MenuNavigator menuNavigator,
            MuscleHelper muscleHelper,
            ExerciseDataParser exerciseDataParser) {
        this.languageManager = languageManager;
        this.inputHelper = inputHelper;
        this.menuNavigator = menuNavigator;
        this.muscleHelper = muscleHelper;
        this.exerciseDataParser = exerciseDataParser;
        loadExercises();
    }

    public void loadExercises() {
        exercises.addAll(exerciseDataParser.parseExercises());
    }

    // Get all Exercises
    public List<Exercise> getAllExercises() {
        return Collections.unmodifiableList(exercises);
    }

    // Get one specific Exercise
    public Exercise getExercise(int index) {
        return exercises.get(index);
    }

    // Get specific set of Exercises
    public Set<Exercise> getMuscleExercises(String muscle) {
        Set<Exercise> result = new HashSet<>();
        for (Exercise e : exercises) {
            if (e.getPrimaryMuscle().equals(muscle) || e.getSecondaryMuscles().contains(muscle)) {
                result.add(e);
            }
        }
        return result;
    }

    // Find exercise by name
    public Exercise findByName(String name) {
        for (Exercise e : exercises) {
            if (e.getExerciseName().equalsIgnoreCase(name.trim()))
                return e;
        }
        return null;
    }

    // Display exercises in a clear format
    public void printExercises(Collection<Exercise> exerciseCollection) {
        if (exerciseCollection.isEmpty()) {
            System.out
                    .println(ConsoleHelper.WARNING + languageManager.get("exercise.list.empty") + ConsoleHelper.RESET);
            return;
        }

        int longestName = 0;
        for (Exercise e : exerciseCollection) {
            int nameLength = e.getExerciseName().length();
            if (nameLength > longestName) {
                longestName = nameLength + 6;
            }
        }

        System.out.println();
        System.out.println(ConsoleHelper.HEADER + languageManager.get("exercise.list.title") + ConsoleHelper.RESET);
        System.out.println();
        int index = 1;
        for (Exercise e : exerciseCollection) {
            String name = index + ". " + e.getExerciseName();
            String nameWithArrow = String.format("%-" + (longestName + 12) + "s",
                    name + " ".repeat(longestName - e.getExerciseName().length()) + " ->");
            String primary = ConsoleHelper.VALUE + e.getPrimaryMuscle() + ConsoleHelper.RESET;
            String secondary = ConsoleHelper.VALUE + String.join(", ", e.getSecondaryMuscles()) + ConsoleHelper.RESET;
            String equipment = ConsoleHelper.VALUE + e.getEquipment() + ConsoleHelper.RESET;

            System.out.printf(languageManager.get("exercise.list.primary"),
                    ConsoleHelper.HEADER + nameWithArrow + ConsoleHelper.RESET,
                    ConsoleHelper.LABEL, ConsoleHelper.RESET,
                    primary);
            System.out.printf(languageManager.get("exercise.list.secondary"), " ".repeat(longestName + 12),
                    ConsoleHelper.LABEL,
                    ConsoleHelper.RESET, secondary);
            System.out.printf(languageManager.get("exercise.list.equipment"), " ".repeat(longestName + 12),
                    ConsoleHelper.LABEL,
                    ConsoleHelper.RESET, equipment);
            index++;
        }
    }

    public void printExerciseDescription(Exercise exercise) {
        System.out.println(exercise.getDescription());
    }

    private void handleSelection(List<Exercise> filteredExercises, List<Exercise> chosenExercises) {
        boolean moreExercises = true;
        while (moreExercises) {
            int index = inputHelper.getIntValue(
                    ConsoleHelper.VALUE + languageManager.get("exercise.prompt.enterNumber")
                            + ConsoleHelper.RESET,
                    1,
                    filteredExercises.size());
            Exercise chosen = filteredExercises.get(index - 1);

            boolean add = inputHelper.getYesNo(String.format(
                    languageManager.get("exercise.prompt.addConfirm"),
                    chosen.getExerciseName(), chosen.getDescription()));

            if (add) {
                addExercise(chosenExercises, chosen);
            } else {
                System.out.println(
                        ConsoleHelper.YELLOW + languageManager.get("exercise.message.cancelled")
                                + ConsoleHelper.RESET);
            }
            if (!inputHelper.getYesNo(languageManager.get("exercise.prompt.more")))
                moreExercises = false;
        }
    }

    private void addExercise(List<Exercise> chosenExercises, Exercise exercise) {
        if (!chosenExercises.contains(exercise)) {
            chosenExercises.add(exercise);
            System.out.printf(languageManager.get("exercise.prompt.youAdded") + ConsoleHelper.HEADER
                    + exercise.getExerciseName()
                    + ConsoleHelper.RESET + "'%n");
        } else {
            System.out.printf(ConsoleHelper.WARNING + languageManager.get("exercise.message.exists")
                    + ConsoleHelper.RESET);
        }
    }

    public List<Exercise> selectExercisesFromList(List<Exercise> exercises) {
        List<Exercise> filteredExercises = new ArrayList<>(exercises);
        List<Exercise> chosenExercises = new ArrayList<>();

        Map<String, Runnable> listActions = new HashMap<>();
        listActions.put(languageManager.get("exercise.select.key"),
                () -> handleSelection(filteredExercises, chosenExercises));
        listActions.put(languageManager.get("exercise.exit.key"), () -> {
        });

        menuNavigator.runMenuNavigator(listActions, "exercise.prompt.navigate", null);
        return chosenExercises;
    }

    public List<Exercise> getExerciseByPrimaryMuscles(List<String> muscles) {
        List<Exercise> filteredExercises = new ArrayList<>();
        for (Exercise e : exercises) {
            if (muscles.contains(e.getPrimaryMuscle())) {
                filteredExercises.add(e);
            }
        }
        return filteredExercises;
    }

    public List<Exercise> getExerciseBySecondaryMuscles(List<String> muscles) {
        List<Exercise> filteredExercises = new ArrayList<>();
        for (Exercise e : exercises) {
            boolean match = false;
            for (String muscle : e.getSecondaryMuscles()) {
                if (muscles.contains(muscle)) {
                    match = true;
                }
            }
            if (match)
                filteredExercises.add(e);
        }
        return filteredExercises;
    }

    public List<Exercise> getExerciseByEither(List<String> muscles) {
        List<Exercise> filteredExercises = new ArrayList<>();
        for (Exercise e : exercises) {
            boolean matchPrimary = muscles.contains(e.getPrimaryMuscle());
            boolean matchSecondary = false;
            for (String muscle : e.getSecondaryMuscles()) {
                if (muscles.contains(muscle)) {
                    matchSecondary = true;
                }
            }
            if (matchPrimary || matchSecondary)
                filteredExercises.add(e);
        }
        return filteredExercises;
    }

    public void filterExercises(String filterType) {
        List<String> musclesToFilter = muscleHelper.selectMuscleGroups(muscleHelper.getMuscleGroups(),
                muscleHelper.getMuscleMatrix(), true, 0);
        List<Exercise> filteredExercises = new ArrayList<>();

        switch (filterType.toLowerCase()) {
            case "primary" -> filteredExercises = getExerciseByPrimaryMuscles(musclesToFilter);
            case "secondary" -> filteredExercises = getExerciseBySecondaryMuscles(musclesToFilter);
            case "either" -> filteredExercises = getExerciseByEither(musclesToFilter);
            default -> {
                System.out.println(ConsoleHelper.WARNING + languageManager.get("exercise.list.unknownFilter")
                        + ConsoleHelper.RESET);
                return;
            }
        }
        printExercises(filteredExercises);
        List<Exercise> selected = selectExercisesFromList(filteredExercises);
    }

    public void filterPrimary() {
        filterExercises("primary");
    }

    public void filterSecondary() {
        filterExercises("secondary");
    }

    public void filterEither() {
        filterExercises("either");
    }

    public void viewAllExercises() {
        printExercises(exercises);
    }
}
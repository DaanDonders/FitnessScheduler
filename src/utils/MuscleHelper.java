package utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import language.LanguageManager;
import ui.ConsoleHelper;
import ui.InputHelper;

import java.util.HashSet;

public class MuscleHelper {
    private final Map<String, String[]> connections;
    private final List<String> muscleGroups;
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;

    private Map<String, Set<String>> muscleMatrix = new HashMap<>();

    public MuscleHelper(LanguageManager languageManager, InputHelper inputHelper) {
        this.languageManager = languageManager;
        this.inputHelper = inputHelper;
        this.muscleGroups = initializeMuscleGroups();
        this.connections = initializeConnections();

    }

    private List<String> initializeMuscleGroups() {
        return Arrays.asList("Pecs", "Shoulders", "Biceps", "Triceps", "Forearms", "Abs",
                "Obliques",
                "Traps", "Lats", "Lower back", "Glutes", "Quads", "Hamstrings", "Calves");
    }

    private Map<String, String[]> initializeConnections() {
        Map<String, String[]> connections = new HashMap<>();
        connections.put("Pecs", new String[] { "Shoulders", "Biceps", "Triceps", "Lats" });
        connections.put("Shoulders", new String[] { "Pecs", "Biceps", "Triceps", "Lats" });
        connections.put("Biceps", new String[] { "Pecs", "Shoulders", "Triceps", "Lats" });
        connections.put("Triceps", new String[] { "Pecs", "Shoulders", "Biceps", "Lats" });
        connections.put("Forearms", new String[] { "Lower back", "Glutes", "Hamstrings", "Calves" });
        connections.put("Abs", new String[] { "Obliques", "Traps", "Lower back", "Quads", "Calves" });
        connections.put("Obliques", new String[] { "Abs", "Traps", "Lower back", "Glutes" });
        connections.put("Traps", new String[] { "Abs", "Obliques", "Lats", "Hamstrings" });
        connections.put("Lats", new String[] { "Pecs", "Shoulders", "Biceps", "Triceps", "Traps" });
        connections.put("Lower back", new String[] { "Forearms", "Abs", "Obliques", "Quads" });
        connections.put("Glutes", new String[] { "Forearms", "Obliques", "Hamstrings", "Calves" });
        connections.put("Quads", new String[] { "Abs", "Lower back", "Hamstrings", "Calves" });
        connections.put("Hamstrings", new String[] { "Forearms", "Traps", "Glutes", "Quads" });
        connections.put("Calves", new String[] { "Forearms", "Abs", "Glutes", "Quads" });
        return connections;
    }

    public List<String> getMuscleGroups() {
        return Collections.unmodifiableList(muscleGroups);
    }

    public Map<String, String[]> getConnections() {
        return Collections.unmodifiableMap(connections);
    }

    public Map<String, Set<String>> buildMatrix() {
        for (String key : getConnections().keySet()) {
            matrixMaker(muscleMatrix, key,
                    connections.get(key));
        }
        return muscleMatrix;
    }

    public Map<String, Set<String>> getMuscleMatrix() {
        if (muscleMatrix == null)
            muscleMatrix = buildMatrix();
        return Collections.unmodifiableMap(muscleMatrix);
    }

    private void matrixMaker(Map<String, Set<String>> matrix, String muscle, String[] connectedMuscles) {
        matrix.putIfAbsent(muscle, new HashSet<>());
        matrix.get(muscle).addAll(Arrays.asList(connectedMuscles));
    }

    public void printMuscleGroups(List<String> muscleGroups) {
        String headerColor = ConsoleHelper.HEADER;
        String indexColor = ConsoleHelper.LABEL;
        String muscleColor = ConsoleHelper.VALUE;
        String reset = ConsoleHelper.RESET;

        System.out.println("\n" + headerColor + languageManager.get("exercise.header.muscleGroups") + reset);
        int index = 1;
        for (String group : muscleGroups) {
            System.out.printf("%s%2d.%s %s%s%n", indexColor, index++, reset, muscleColor, group + reset);
        }
        System.out.println();
    }

    public List<String> selectMuscleGroups(List<String> muscleGroups,
            Map<String, Set<String>> muscleMatrix, boolean allowMultiple, int requiredCount) {
        List<String> selectedMuscles = new ArrayList<>();

        if (requiredCount == 2 && !allowMultiple) {
            printMuscleGroups(muscleGroups);
            int firstChoice = inputHelper.getIntValue(languageManager.get("exercise.prompt.selectPrimary"), 1,
                    muscleGroups.size());
            String muscle1 = muscleGroups.get(firstChoice - 1);
            System.out.printf(languageManager.get("exercise.selected.primary"), muscle1);
            List<String> connectedMuscles = new ArrayList<>(muscleMatrix.get(
                    muscle1));

            System.out
                    .printf(languageManager.get("exercise.prompt.selectRelated"), muscle1);
            printMuscleGroups(connectedMuscles);
            int secondChoice = inputHelper.getIntValue(languageManager.get("exercise.prompt.selectSecondary"), 1,
                    connectedMuscles.size());
            String muscle2 = connectedMuscles.get(secondChoice - 1);
            System.out.printf(languageManager.get("exercise.selected.pair"), muscle1, muscle2);

            selectedMuscles.clear();
            selectedMuscles.add(muscle1);
            selectedMuscles.add(muscle2);
        } else {
            printMuscleGroups(muscleGroups);

            boolean addMore = true;
            while (addMore) {
                int choice = inputHelper.getIntValue(languageManager.get("exercise.prompt.enterMuscleNumber"), 1,
                        muscleGroups.size());
                String muscleChoice = muscleGroups.get(choice - 1);

                if (!selectedMuscles.contains(muscleChoice)) {
                    selectedMuscles.add(muscleChoice);
                    System.out.printf(languageManager.get("exercise.prompt.addedMuscle"), muscleChoice);
                } else {
                    System.out.println(languageManager.get("exercise.prompt.alreadyMuscle"));
                }

                if (requiredCount > 0 && selectedMuscles.size() >= requiredCount)
                    addMore = false;
                addMore = allowMultiple && inputHelper.getYesNo(languageManager.get("exercise.prompt.addAnother"));
            }
        }
        return selectedMuscles;
    }
}
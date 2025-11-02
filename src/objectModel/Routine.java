package objectModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Routine {
    private String name;
    private List<Exercise> exercises;
    private String description;
    private int difficulty;
    private int timesUsed;

    public Routine() {
        this.exercises = new ArrayList<>();
    }

    public Routine(String name, List<Exercise> exercises, String description, int difficulty, int timesUsed) {
        this.name = name;
        this.exercises = new ArrayList<>(exercises);
        this.description = description;
        this.difficulty = difficulty;
        this.timesUsed = timesUsed;
    }

    public String getName() {
        return name;
    }

    public List<Exercise> getExercises() {
        return Collections.unmodifiableList(exercises);
    }

    public String getDescription() {
        return description;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getTimesUsed() {
        return timesUsed;
    }

    public void setRoutineName(String name) {
        this.name = name;
    }

    public void setExercises(List<Exercise> exercises) {
        this.exercises = new ArrayList<>(exercises);
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public void setTimesUsed(int timesUsed) {
        this.timesUsed = timesUsed;
    }

    public void incrementTimesUsed() {
        timesUsed++;
    }

    public String toString() {
        return String.format("Routine{Name='%s', Exercises='%s', Description='%s', Difficulty='%s', Times used='%s'}%n",
                name, exercises, description, difficulty, timesUsed);
    }
}
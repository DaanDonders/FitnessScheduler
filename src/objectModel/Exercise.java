package objectModel;

import java.util.HashSet;
import java.util.Set;

public class Exercise {
    private String name;
    private String primaryMuscle;
    private Set<String> secondaryMuscles;
    private String equipment;
    private String description;

    public Exercise() {
        this.secondaryMuscles = new HashSet<>();
    }

    // constructor for Object Exercise
    public Exercise(String name, String primaryMuscle, Set<String> secondaryMuscles, String equipment,
            String description) {
        this.name = name;
        this.primaryMuscle = primaryMuscle;
        this.secondaryMuscles = secondaryMuscles;
        this.equipment = equipment;
        this.description = description;
    }

    public String getExerciseName() {
        return name;
    }

    public String getPrimaryMuscle() {
        return primaryMuscle;
    }

    public Set<String> getSecondaryMuscles() {
        return secondaryMuscles;
    }

    public String getEquipment() {
        return equipment;
    }

    public String getDescription() {
        return description;
    }

    public void setExerciseName(String name) {
        this.name = name;
    }

    public void setPrimaryMuscle(String primaryMuscle) {
        this.primaryMuscle = primaryMuscle;
    }

    public void setSecondaryMuscles(Set<String> secondaryMuscles) {
        this.secondaryMuscles = new HashSet<>(secondaryMuscles);
    }

    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String toString() {
        return String.format("Exercise{name='%s', Primary='%s', Secondary='%s', Equipment='%s', Description='%s'}%n",
                name, primaryMuscle, secondaryMuscles, equipment, description);
    }
}

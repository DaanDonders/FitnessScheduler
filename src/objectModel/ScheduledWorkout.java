package objectModel;

public class ScheduledWorkout {
    private String name;
    private boolean completed;

    public ScheduledWorkout() {
    }

    public ScheduledWorkout(String name) {
        this.name = name;
        this.completed = false;
    }

    public String getName() {
        return name;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return name + (completed ? " (Completed)" : " (Pending)");
    }
}
package utils;

import java.util.Scanner;
import objectModel.ScheduledWorkout;
import ui.InputHelper;

public class LiveWorkoutHelp {
    private final InputHelper inputHelper;

    public LiveWorkoutHelp(InputHelper inputHelper) {
        this.inputHelper = inputHelper;
    }

    public void completer(ScheduledWorkout sw, Scanner scanner) {
        boolean done = inputHelper.getYesNo("Mark workout as completed? (y/n): ");
        if (done)
            sw.setCompleted(true);
        return;
    }
}
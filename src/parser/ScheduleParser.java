package parser;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import objectModel.ScheduledWorkout;

public class ScheduleParser {
    private final String scheduleFilePath;

    public ScheduleParser(String scheduleFilePath) {
        this.scheduleFilePath = scheduleFilePath;
    }

    public Map<LocalDate, List<ScheduledWorkout>> loadSchedule() {
        Map<LocalDate, List<ScheduledWorkout>> schedule = new HashMap<>();

        try (FileReader reader = new FileReader(scheduleFilePath)) {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(reader);

            for (Object key : jsonObject.keySet()) {
                LocalDate date = LocalDate.parse((String) key);
                JSONArray workoutsArray = (JSONArray) jsonObject.get(key);
                List<ScheduledWorkout> workouts = new ArrayList<>();

                for (Object obj : workoutsArray) {
                    JSONObject workoutObject = (JSONObject) obj;
                    String name = (String) workoutObject.get("name");
                    boolean completed = (Boolean) workoutObject.get("completed");

                    ScheduledWorkout workout = new ScheduledWorkout(name);
                    workout.setCompleted(completed);
                    workouts.add(workout);
                }
                schedule.put(date, workouts);
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }

        return schedule;
    }

    @SuppressWarnings("unchecked") // to suppress warnings for JSON.simple library
    public void saveSchedule(Map<LocalDate, List<ScheduledWorkout>> schedule) {
        JSONObject root = new JSONObject();
        for (Map.Entry<LocalDate, List<ScheduledWorkout>> entry : schedule.entrySet()) {
            JSONArray workoutsArray = new JSONArray();

            for (ScheduledWorkout workout : entry.getValue()) {
                JSONObject workoutObject = new JSONObject();
                workoutObject.put("name", workout.getName());
                workoutObject.put("completed", workout.isCompleted());
                workoutsArray.add(workoutObject);
            }
            root.put(entry.getKey().toString(), workoutsArray);
        }

        try (FileWriter writer = new FileWriter(scheduleFilePath)) {
            writer.write(root.toJSONString());
            writer.flush();
            System.out.println(scheduleFilePath + " file updated successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

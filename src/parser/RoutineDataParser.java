package parser;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import objectModel.Exercise;
import objectModel.Routine;
import utils.ExerciseHelper;

public class RoutineDataParser {
    private final ExerciseHelper exerciseHelper;
    private final String routinesFilePath;

    public RoutineDataParser(ExerciseHelper exerciseHelper, String routinesFilePath) {
        this.exerciseHelper = exerciseHelper;
        this.routinesFilePath = routinesFilePath;
    }

    public List<Routine> parseRoutines() {
        List<Routine> routines = new ArrayList<Routine>();

        try (FileReader reader = new FileReader(routinesFilePath)) {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(reader);

            JSONArray routineArray = (JSONArray) jsonObject.get("routines");
            Iterator<?> iterator = routineArray.iterator();

            while (iterator.hasNext()) {
                JSONObject routineObject = (JSONObject) iterator.next();
                Routine routine = new Routine();
                routine.setRoutineName((String) routineObject.get("name"));
                routine.setDescription((String) routineObject.get("description"));
                routine.setDifficulty(((Long) routineObject.get("difficulty")).intValue());
                routine.setTimesUsed(((Long) routineObject.get("timesUsed")).intValue());

                JSONArray exercisesArray = (JSONArray) routineObject.get("exercises");
                List<Exercise> exercises = new ArrayList<>();
                for (Object obj : exercisesArray) {
                    String exerciseArray = (String) obj;
                    Exercise e = exerciseHelper.findByName(exerciseArray);
                    if (e != null) {
                        exercises.add(e);
                    } else {
                        System.out.printf("Exercise '%s' not found in database.%n", exerciseArray);
                    }
                }
                routine.setExercises(exercises);
                routines.add(routine);
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
        return routines;
    }

    @SuppressWarnings("unchecked") // to suppress warnings for JSON.simple library
    public void saveRoutines(List<Routine> routines) {
        JSONArray routineArray = new JSONArray();
        for (Routine routine : routines) {
            JSONObject routineObject = new JSONObject();
            routineObject.put("name", routine.getName());
            routineObject.put("description", routine.getDescription());
            routineObject.put("difficulty", routine.getDifficulty());
            routineObject.put("timesUsed", routine.getTimesUsed());

            JSONArray exercisesArray = new JSONArray();
            for (Exercise exercise : routine.getExercises()) {
                exercisesArray.add(exercise.getExerciseName());
            }
            routineObject.put("exercises", exercisesArray);
            routineArray.add(routineObject);
        }

        JSONObject root = new JSONObject();
        root.put("routines", routineArray);
        try (FileWriter writer = new FileWriter(routinesFilePath)) {
            writer.write(root.toJSONString());
            writer.flush();
            System.out.println(routinesFilePath + " file updated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

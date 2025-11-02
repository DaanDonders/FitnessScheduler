package parser;

import java.io.FileReader;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import objectModel.Exercise;

public class ExerciseDataParser {
    private final String exercisesFilePath;

    public ExerciseDataParser(String exercisesFilePath) {
        this.exercisesFilePath = exercisesFilePath;
    }

    public List<Exercise> parseExercises() {
        List<Exercise> exercises = new ArrayList<Exercise>();

        try (FileReader reader = new FileReader(exercisesFilePath)) {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(reader);

            JSONArray exerciseArray = (JSONArray) jsonObject.get("exercises");
            Iterator<?> iterator = exerciseArray.iterator();

            while (iterator.hasNext()) {
                JSONObject exerciseObject = (JSONObject) iterator.next();
                Exercise exercise = new Exercise();
                exercise.setExerciseName((String) exerciseObject.get("name"));
                exercise.setPrimaryMuscle((String) exerciseObject.get("primary"));
                exercise.setEquipment(((String) exerciseObject.get("equipment")));
                exercise.setDescription(((String) exerciseObject.get("description")));

                JSONArray secondaryArray = (JSONArray) exerciseObject.get("secondary");
                Set<String> secondaryMuscles = new HashSet<>();
                for (Object obj : secondaryArray) {
                    String muscle = (String) obj;
                    secondaryMuscles.add(muscle);
                }

                exercise.setSecondaryMuscles(secondaryMuscles);
                exercises.add(exercise);
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }

        return exercises;
    }
}
package utils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import language.LanguageManager;
import ui.ConsoleHelper;
import ui.InputHelper;
import objectModel.Routine;
import objectModel.ScheduledWorkout;
import parser.ScheduleParser;

public class ScheduleHelper {
    private final ZoneId timeZone = ZoneId.of("Europe/Amsterdam");
    private final int columnWidth = 25;
    private final int maxRoutinesPerDay = 3;
    private final LocalDate originalWeekStart = getStartOfCurrentWeek();
    private LocalDate currentWeekStart = originalWeekStart;

    private final Map<LocalDate, List<ScheduledWorkout>> schedule = new HashMap<>();
    private final LanguageManager languageManager;
    private final InputHelper inputHelper;
    private final ScheduleParser scheduleParser;
    private final Locale locale;

    private Map<Integer, ScheduledWorkout> currentWorkoutLookup = new HashMap<>();
    private Map<Integer, LocalDate> currentDateLookup = new HashMap<>();

    public ScheduleHelper(LanguageManager languageManager,
            InputHelper inputHelper, ScheduleParser scheduleParser) {
        this.languageManager = languageManager;
        this.inputHelper = inputHelper;
        this.scheduleParser = scheduleParser;
        this.locale = languageManager.getLocale();
        loadSchedule();
    }

    public Map<LocalDate, List<ScheduledWorkout>> getschedule() {
        return Collections.unmodifiableMap(schedule);
    }

    public void loadSchedule() {
        schedule.putAll(scheduleParser.loadSchedule());
    }

    public void saveSchedule() {
        scheduleParser.saveSchedule(schedule);
    }

    private LocalDate getToday() {
        return ZonedDateTime.now(timeZone).toLocalDate();
    }

    private LocalDate getStartOfCurrentWeek() {
        return ZonedDateTime.now(timeZone).toLocalDate().with(DayOfWeek.MONDAY);
    }

    private void clearLookup() {
        currentWorkoutLookup.clear();
        currentDateLookup.clear();
    }

    private String getDayColor(LocalDate day) {
        if (day.equals(getToday())) {
            return ConsoleHelper.LABEL;
        } else {
            return ConsoleHelper.GRAY;
        }
    }

    private boolean isHighlightedDay(LocalDate day) {
        LocalDate today = getToday();
        return day.equals(today) || day.minusDays(1).equals(today);
    }

    private void printWeekBorder(LocalDate start) {
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            String color = getDayColor(day);
            if (isHighlightedDay(day)) {
                System.out.printf(ConsoleHelper.LABEL + "+" + ConsoleHelper.RESET);
            } else {
                System.out.printf(ConsoleHelper.GRAY + "+" + ConsoleHelper.RESET);
            }
            System.out.print(color + "-".repeat(columnWidth) + ConsoleHelper.RESET);
        }
        System.out.println(getDayColor(start.plusDays(6)) + "+" + ConsoleHelper.RESET);

    }

    public void displayCurrentWeek(LocalDate start) {
        clearLookup();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(languageManager.get("schedule.datePattern"), locale);
        int year = currentWeekStart.getYear();
        String title = String.format(ConsoleHelper.HEADER + languageManager.get("schedule.title") + ConsoleHelper.RESET,
                year);
        int totalWidth = 7 * (columnWidth + 1) + 1;
        int indentation = (totalWidth - title.length()) / 2;
        System.out.printf(" ".repeat(Math.max(0, indentation)) + title);

        // top border
        printWeekBorder(start);

        // day headers
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            String color = getDayColor(day);
            String header = String.format("%-" + columnWidth + "s", day.format(fmt));
            if (isHighlightedDay(day)) {
                System.out.printf(ConsoleHelper.LABEL + "|" + ConsoleHelper.RESET);
            } else {
                System.out.printf(ConsoleHelper.GRAY + "|" + ConsoleHelper.RESET);
            }

            System.out.print(color + header + ConsoleHelper.RESET);
        }
        System.out.println(getDayColor(start.plusDays(6)) + "|" + ConsoleHelper.RESET);

        // separator
        printWeekBorder(start);

        // routines
        int workoutCounter = 1;
        for (int row = 0; row < maxRoutinesPerDay; row++) {
            for (int d = 0; d < 7; d++) {
                LocalDate day = start.plusDays(d);
                List<ScheduledWorkout> routines = schedule.getOrDefault(day, Collections.emptyList());

                if (isHighlightedDay(day)) {
                    System.out.printf(ConsoleHelper.LABEL + "|" + ConsoleHelper.RESET);
                } else {
                    System.out.printf(ConsoleHelper.GRAY + "|" + ConsoleHelper.RESET);
                }

                String rawContent;
                String contentColor;
                if (row < routines.size()) {
                    ScheduledWorkout sw = routines.get(row);
                    currentWorkoutLookup.put(workoutCounter, sw);
                    currentDateLookup.put(workoutCounter, day);
                    rawContent = String.format("[%d] %s", workoutCounter, sw.getName());
                    contentColor = sw.isCompleted() ? ConsoleHelper.LABEL : ConsoleHelper.MAGENTA;
                    workoutCounter++;
                } else {
                    rawContent = languageManager.get("schedule.empty");
                    contentColor = ConsoleHelper.WARNING;
                }

                // print color codes separately from indentations or it will misalign
                System.out.print(contentColor);
                System.out.print(String.format("%-" + columnWidth + "s", rawContent));
                System.out.print(ConsoleHelper.RESET);
            }
            System.out.println(getDayColor(start.plusDays(6)) + "|" + ConsoleHelper.RESET);
        }

        // bottom border
        printWeekBorder(start);
    }

    private boolean hasNoWorkouts(String actionMessage) {
        if (currentWorkoutLookup.isEmpty()) {
            System.out.printf(ConsoleHelper.WARNING + languageManager.get("schedule.noWorkouts") + ConsoleHelper.RESET,
                    actionMessage);
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
            return true;
        }
        return false;
    }

    public ScheduledWorkout selectWorkout() {
        if (hasNoWorkouts(languageManager.get("schedule.action.view")))
            return null;
        int choice = inputHelper.getIntValue(languageManager.get("schedule.prompt.selectWorkout"), 1,
                currentWorkoutLookup.size());
        return currentWorkoutLookup.get(choice);
    }

    public void deleteWorkout() {
        if (hasNoWorkouts(languageManager.get("schedule.action.delete")))
            return;
        else {
            int choice = inputHelper.getIntValue(languageManager.get("schedule.prompt.deleteWorkout"), 1,
                    currentWorkoutLookup.size());
            ScheduledWorkout toDelete = currentWorkoutLookup.get(choice);
            LocalDate date = currentDateLookup.get(choice);
            schedule.get(date).remove(toDelete);
            if (schedule.get(date).isEmpty()) {
                schedule.remove(date);
            }
            System.out.printf(ConsoleHelper.MAGENTA + languageManager.get("schedule.deleted") + ConsoleHelper.RESET,
                    toDelete.getName(), date);
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
        }
    }

    public ScheduledWorkout markWorkoutComplete() {
        if (hasNoWorkouts(languageManager.get("schedule.action.complete")))
            return null;
        int choice = inputHelper
                .getIntValue(languageManager.get("schedule.prompt.completeWorkout"), 1,
                        currentWorkoutLookup.size());
        ScheduledWorkout toComplete = currentWorkoutLookup.get(choice);
        LocalDate date = currentDateLookup.get(choice);

        if (toComplete == null || date == null)
            return null;

        toComplete.setCompleted(true);

        System.out.printf(
                ConsoleHelper.MAGENTA + languageManager.get("schedule.markedComplete") + ConsoleHelper.RESET,
                toComplete.getName());
        inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
        return toComplete;
    }

    public void addToSchedule(Routine routine) {
        if (routine == null) {
            System.out.printf(
                    ConsoleHelper.WARNING + languageManager.get("schedule.noRoutineSelected") + ConsoleHelper.RESET);
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
            return;
        }

        String routineName = routine.getName();
        if (routineName == null || routineName.isBlank()) {
            System.out.printf(
                    ConsoleHelper.WARNING + languageManager.get("schedule.invalidRoutine") + ConsoleHelper.RESET);
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
            return;
        }

        LocalDate date = inputHelper.getDate(languageManager.get("schedule.prompt.date"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        List<ScheduledWorkout> routinesForDate = schedule.getOrDefault(date, new ArrayList<>());
        if (routinesForDate.size() >= maxRoutinesPerDay) {
            System.out.printf(
                    ConsoleHelper.WARNING + languageManager.get("schedule.limitReached")
                            + ConsoleHelper.RESET,
                    date, maxRoutinesPerDay);
        } else {
            ScheduledWorkout sw = new ScheduledWorkout(routineName);
            routinesForDate.add(sw);
            schedule.put(date, routinesForDate);
            System.out.printf(ConsoleHelper.MAGENTA + languageManager.get("schedule.added") + ConsoleHelper.RESET,
                    routineName, date.format(formatter));
            inputHelper.waitForEnter(languageManager.get("prompt.pressEnter"));
        }
    }

    public void nextWeek() {
        currentWeekStart = currentWeekStart.plusWeeks(1);
    }

    public void previousWeek() {
        currentWeekStart = currentWeekStart.minusWeeks(1);
    }

    public void currentWeek() {
        currentWeekStart = originalWeekStart;
    }

    public LocalDate getCurrentWeekStart() {
        return currentWeekStart;
    }
}
package com.fmi.myfitnesspal.command.exercise;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;

import java.time.LocalDate;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.calculateWeekNumberFromDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.formatTimeDuration;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_DATE_IN_EXERCISE_DIARY_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_ENTRY_THIS_WEEK_IN_EXERCISE_DIARY_MESSAGE;


public final class GetWeeklyCardioCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "get-weekly-cardio";
    private static final int ARGUMENTS_COUNT = 1;
    private final ExerciseDiary exerciseDiary;

    public GetWeeklyCardioCommand(ExerciseDiary diary) {
        this.exerciseDiary = diary;
    }


    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        String input = arguments.get(0);
        LocalDate currentWeekDay = resolveMondayDateFrom(input);
        int weekNumber = calculateWeekNumberFromDate(currentWeekDay);

        int weeklyCaloriesBurned = 0;
        int weeklyCardioDuration = 0;
        for (int dayCounter = 1; dayCounter <= 7; dayCounter++) {
            try {
                weeklyCaloriesBurned += exerciseDiary.getBurnedDailyCaloriesByCardio(currentWeekDay);
                weeklyCardioDuration += exerciseDiary.getDailyCardioDuration(currentWeekDay);
            } catch (IllegalArgumentException e) {
                System.out.println(NOT_EXISTING_DATE_IN_EXERCISE_DIARY_MESSAGE);
            }

            currentWeekDay = currentWeekDay.plusDays(1);
        }

        if (weeklyCaloriesBurned == 0 && weeklyCardioDuration == 0) {
            throw new IllegalArgumentException(NO_ENTRY_THIS_WEEK_IN_EXERCISE_DIARY_MESSAGE);
        }

        String cardioDurationFormatted = formatTimeDuration(weeklyCardioDuration);
        return String.format("Week %d: burned %d kcal, time spent %s",
                weekNumber,
                weeklyCaloriesBurned,
                cardioDurationFormatted);
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <weekNumber> " + "or <date>";
    }
}

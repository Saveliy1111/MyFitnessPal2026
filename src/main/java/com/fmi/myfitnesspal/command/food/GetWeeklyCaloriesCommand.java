package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.util.List;
import java.time.LocalDate;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.calculateMondayDateFromWeekNumber;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveWeekNumberFrom;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;


public final class GetWeeklyCaloriesCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "get-weekly-calories-consumed";
    private static final int ARGUMENTS_COUNT = 1;
    private final FoodDiary foodDiary;

    public GetWeeklyCaloriesCommand(FoodDiary foodDiary) {
        this.foodDiary = foodDiary;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        String input = arguments.get(0);
        int weekNumber = resolveWeekNumberFrom(input);
        LocalDate currentWeekDay = calculateMondayDateFromWeekNumber(weekNumber);

        double weeklyCalories = 0;
        double weeklyProteins = 0;
        double weeklyCarbs = 0;
        double weeklyFats = 0;
        for (int dayCounter = 1; dayCounter <= 7; dayCounter++) {
            try {
                weeklyCalories += foodDiary.getDailyCaloriesByDate(currentWeekDay);
                weeklyProteins += foodDiary.getDailyProteinByDate(currentWeekDay);
                weeklyCarbs += foodDiary.getDailyCarbsByDate(currentWeekDay);
                weeklyFats += foodDiary.getDailyFatsByDate(currentWeekDay);
            } catch (IllegalArgumentException e) {
                System.out.printf("No calories and macronutrients logged on date: %s\n ", currentWeekDay);
            }

            currentWeekDay = currentWeekDay.plusDays(1);
        }

        String formattedResult = String.format(
                "Week %d: %.1f kcal, {%.1f protein, %.1f carbs, %.1f fats}",
                weekNumber,
                weeklyCalories,
                weeklyProteins,
                weeklyCarbs,
                weeklyFats
        );
        return formattedResult;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <weekNumber>";
    }
}

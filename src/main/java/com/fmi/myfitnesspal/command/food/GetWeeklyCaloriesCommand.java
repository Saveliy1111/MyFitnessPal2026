package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.util.List;
import java.time.LocalDate;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.calculateWeekNumberFromDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_ENTRY_THIS_WEEK_IN_FOOD_DIARY_MESSAGE;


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
        LocalDate currentWeekDay = resolveMondayDateFrom(input);
        int weekNumber = calculateWeekNumberFromDate(currentWeekDay);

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
                System.out.println(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE);
            }

            currentWeekDay = currentWeekDay.plusDays(1);
        }

        if (weeklyCalories == 0 && weeklyProteins == 0 && weeklyCarbs == 0 && weeklyFats == 0) {
            throw new IllegalArgumentException(NO_ENTRY_THIS_WEEK_IN_FOOD_DIARY_MESSAGE);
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

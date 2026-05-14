package com.fmi.myfitnesspal.command.nutrition.report;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;

import java.util.List;
import java.time.LocalDate;
import static com.fmi.myfitnesspal.constants.GlobalConstants.EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE;

public final class GetWeeklyCaloriesCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "get-weekly-calories-consumed    ";
    private final FoodDiary foodDiary;
    private final WeekDateParser weekDateParser;

    public GetWeeklyCaloriesCommand(FoodDiary foodDiary, WeekDateParser weekDateParser) {
        this.foodDiary = foodDiary;
        this.weekDateParser = weekDateParser;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        LocalDate currentWeekDay = weekDateParser.parseMonday(arguments);
        int weekNumber = weekDateParser.calculateWeekNumberFromDate(currentWeekDay);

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
            throw new IllegalArgumentException(EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE);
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
        return "Usage: " + COMMAND_NAME + "<date> or <weekNumber> or <weekNumber> + <year>";
    }
}

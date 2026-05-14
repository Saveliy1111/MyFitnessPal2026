package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.DATE_FORMATTER;
import static com.fmi.myfitnesspal.constants.GlobalConstants.EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE;

public final class WeeklyMacronutrientsPieChartStrategy implements PieChartStrategy {
    private final FoodDiary foodDiary;
    private final WeekDateParser weekDateParser;

    public WeeklyMacronutrientsPieChartStrategy(FoodDiary foodDiary, WeekDateParser weekDateParser) {
        this.foodDiary = foodDiary;
        this.weekDateParser = weekDateParser;
    }

    @Override
    public Map<String, Double> extractPieChartData(List<String> arguments) throws InvalidCommandException {
        LocalDate currentWeekDay = weekDateParser.parseMonday(arguments);

        Map<String, Double> pieChartData = new LinkedHashMap<>();
        double weeklyProtein = 0;
        double weeklyCarbs = 0;
        double weeklyFats = 0;

        for (int dayCounter = 0; dayCounter < 7; dayCounter++) {
            try {
                weeklyProtein += foodDiary.getDailyProteinByDate(currentWeekDay);
                weeklyCarbs += foodDiary.getDailyCarbsByDate(currentWeekDay);
                weeklyFats += foodDiary.getDailyFatsByDate(currentWeekDay);
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
            currentWeekDay = currentWeekDay.plusDays(1);
        }

        if (weeklyProtein == 0 && weeklyCarbs == 0 && weeklyFats == 0) {
            throw new IllegalArgumentException(EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE);
        }

        pieChartData.put("protein", weeklyProtein);
        pieChartData.put("carbs", weeklyCarbs);
        pieChartData.put("fats", weeklyFats);

        return pieChartData;
    }

    @Override
    public String generatePieChartTitle(List<String> arguments) throws InvalidCommandException {
        LocalDate mondayDate = weekDateParser.parseMonday(arguments);
        LocalDate sundayDate = mondayDate.plusDays(6);

        return "Weekly macronutrient chart for ("
                + mondayDate.format(DATE_FORMATTER)
                + " - "
                + sundayDate.format(DATE_FORMATTER) + ")";
    }
}

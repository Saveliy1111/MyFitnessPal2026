package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;


public final class DailyMacronutrientsPieChartStrategy implements PieChartStrategy {
    private final FoodDiary foodDiary;

    public DailyMacronutrientsPieChartStrategy(FoodDiary foodDiary) {
        this.foodDiary = foodDiary;
    }

    @Override
    public Map<String, Double> extractPieChartData(List<String> arguments) throws InvalidCommandException {
        String input = arguments.get(0);
        LocalDate dateInput = parseDate(input);

        Map<String, Double> chartData = new LinkedHashMap<>();
        chartData.put("protein", foodDiary.getDailyProteinByDate(dateInput));
        chartData.put("carbs", foodDiary.getDailyCarbsByDate(dateInput));
        chartData.put("fats", foodDiary.getDailyFatsByDate(dateInput));

        return chartData;
    }

    @Override
    public String generatePieChartTitle(List<String> arguments) {
        String input = arguments.get(0);
        return "Daily macronutrients chart for (" + input + ")";
    }
}

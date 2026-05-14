package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;

public final class DailyCaloriesPieChartStrategy implements PieChartStrategy {
    private final FoodDiary foodDiary;

    public DailyCaloriesPieChartStrategy(FoodDiary foodDiary) {
        this.foodDiary = foodDiary;
    }

    @Override
    public Map<String, Double> extractPieChartData(List<String> arguments) throws InvalidCommandException {
        String input = arguments.get(0);
        LocalDate dateInput = parseDate(input);

        Map<String, Double> chartData = new LinkedHashMap<>();

        for (EatingTime eatingTime : EatingTime.values()) {
            double calories = foodDiary.getDailyCaloriesByDateAndEatingTime(dateInput, eatingTime);
            chartData.put(eatingTime.name(), calories);
        }

        return chartData;
    }

    @Override
    public String generatePieChartTitle(List<String> arguments) {
        String input = arguments.get(0);
        return "Daily calories chart for (" + input + ")";
    }
}

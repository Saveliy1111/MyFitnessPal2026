package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;

public final class DailyCaloriesPieChartStrategy implements PieChartStrategy {

    @Override
    public Map<String, Double> extractPieChartData(String input, FoodDiary foodDiary) throws InvalidCommandException {
        LocalDate dateInput = parseDate(input);

        Map<String, Double> chartData = new LinkedHashMap<>();

        for (EatingTime eatingTime : EatingTime.values()) {
            double calories = foodDiary.getDailyCaloriesByDateAndEatingTime(dateInput, eatingTime);
            chartData.put(eatingTime.name(), calories);
        }

        return chartData;
    }

    @Override
    public String generatePieChartTitle(String input) {
        return "Daily calories chart for (" + input + ")";
    }
}

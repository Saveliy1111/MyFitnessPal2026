package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.util.Map;

public interface PieChartStrategy {
    Map<String, Double> extractPieChartData(String input, FoodDiary foodDiary) throws InvalidCommandException;

    String generatePieChartTitle(String input) throws InvalidCommandException;
}

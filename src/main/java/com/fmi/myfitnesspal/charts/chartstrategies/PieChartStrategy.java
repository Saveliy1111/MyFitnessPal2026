package com.fmi.myfitnesspal.charts.chartstrategies;

import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.util.Map;

public interface PieChartStrategy {
    Map<String, Double> extractPieChartData(String input) throws InvalidCommandException;

    String generatePieChartTitle(String input) throws InvalidCommandException;
}

package com.fmi.myfitnesspal.charts.chart_strategies;

import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.util.Map;

public interface PieChartStrategy {
    Map<String, Double> extractPieChartData(String input) throws InvalidCommandException;

    String generatePieChartTitle(String input) throws InvalidCommandException;
}

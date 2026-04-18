package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.util.List;
import java.util.Map;

public interface PieChartStrategy {
    Map<String, Double> extractPieChartData(List<String> arguments) throws InvalidCommandException;

    String generatePieChartTitle(List<String> arguments) throws InvalidCommandException;
}

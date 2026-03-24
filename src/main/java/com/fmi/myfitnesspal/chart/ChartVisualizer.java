package com.fmi.myfitnesspal.chart;

import java.util.Map;

public interface ChartVisualizer {
    void drawPieChart(String title, Map<String, Double> chartData);
}

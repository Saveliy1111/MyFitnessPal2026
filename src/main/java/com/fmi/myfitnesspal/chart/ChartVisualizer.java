package com.fmi.myfitnesspal.chart;

import java.time.LocalDate;
import java.util.Map;

public interface ChartVisualizer {
    void drawPieChart(String title, Map<String, Double> chartData);

    void drawBarChart(String title,
                      Map<LocalDate, Double> targetBarChartData,
                      Map<LocalDate, Double> actualBarChartData);
}

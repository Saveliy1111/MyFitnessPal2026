package com.fmi.myfitnesspal.charts;

import java.util.Map;

public interface PieChartVisualizer {
    void drawPieChart(String title, Map<String, Double> chartData);

}

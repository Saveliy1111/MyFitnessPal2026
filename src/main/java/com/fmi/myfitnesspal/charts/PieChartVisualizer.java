package com.fmi.myfitnesspal.charts;

import java.util.Map;

public interface PieChartVisualizer {
    void draw(String title, Map<String, Double> chartData);

}

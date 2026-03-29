package com.fmi.myfitnesspal.chart.chartdataholder;

import java.util.Map;

public record PieChartConfiguration(
        String title,
        Map<String, Double> chartData
) {

}

package com.fmi.myfitnesspal.chart.dataholder;

import java.util.Map;

public record PieChartConfiguration(
        String title,
        Map<String, Double> chartData
) {

}

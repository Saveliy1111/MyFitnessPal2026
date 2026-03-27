package com.fmi.myfitnesspal.charts.chart_data_holders;

import java.util.List;

public record BarChartConfiguration(
        String title,
        String xAxisTitle,
        String yAxisTitle,
        List<String> xAxisCategories,
        String firstSeriesName,
        List<Double> firstSeriesData,
        String secondSeriesName,
        List<Double> secondSeriesData
) {

}

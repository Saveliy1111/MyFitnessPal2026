package org.external;

import com.fmi.myfitnesspal.charts.BarChartVisualizer;
import com.fmi.myfitnesspal.charts.chart_data_holders.BarChartConfiguration;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.style.CategoryStyler;
import org.knowm.xchart.style.Styler;

import javax.swing.JFrame;

public final class XBarChartVisualizer implements BarChartVisualizer {

    @Override
    public void drawBarChart(BarChartConfiguration barChartConfiguration) {
        CategoryChart barChart = new CategoryChartBuilder()
                .width(1000)
                .height(800)
                .title(barChartConfiguration.title())
                .xAxisTitle(barChartConfiguration.xAxisTitle())
                .yAxisTitle(barChartConfiguration.yAxisTitle())
                .build();

        styleBarChart(barChart);

        barChart.addSeries(barChartConfiguration.firstSeriesName(),
                barChartConfiguration.xAxisCategories(),
                barChartConfiguration.firstSeriesData());
        barChart.addSeries(barChartConfiguration.secondSeriesName(),
                barChartConfiguration.xAxisCategories(),
                barChartConfiguration.secondSeriesData());

        JFrame frame = new SwingWrapper<>(barChart).displayChart();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void styleBarChart(CategoryChart barChart) {
        CategoryStyler styler = barChart.getStyler();
        styler.setLegendPosition(Styler.LegendPosition.OutsideS);
        styler.setAvailableSpaceFill(0.8);
        styler.setOverlapped(false);
    }
}

package org.external;

import com.fmi.myfitnesspal.chart.BarChartVisualizer;
import com.fmi.myfitnesspal.chart.PieChartVisualizer;
import com.fmi.myfitnesspal.chart.chartdataholder.BarChartConfiguration;
import com.fmi.myfitnesspal.chart.chartdataholder.PieChartConfiguration;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.style.CategoryStyler;
import org.knowm.xchart.style.PieStyler;
import org.knowm.xchart.style.Styler;

import javax.swing.JFrame;
import java.util.Map;

public final class XChartVisualizer implements BarChartVisualizer, PieChartVisualizer {
    @Override
    public void draw(BarChartConfiguration barChartConfiguration) {
        CategoryChart barChart = new CategoryChartBuilder()
                .width(1000)
                .height(800)
                .title(barChartConfiguration.title())
                .xAxisTitle(barChartConfiguration.xAxisTitle())
                .yAxisTitle(barChartConfiguration.yAxisTitle())
                .build();

        style(barChart);

        barChart.addSeries(barChartConfiguration.firstSeriesName(),
                barChartConfiguration.xAxisCategories(),
                barChartConfiguration.firstSeriesData());
        barChart.addSeries(barChartConfiguration.secondSeriesName(),
                barChartConfiguration.xAxisCategories(),
                barChartConfiguration.secondSeriesData());

        JFrame frame = new SwingWrapper<>(barChart).displayChart();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void style(CategoryChart barChart) {
        CategoryStyler styler = barChart.getStyler();
        styler.setLegendPosition(Styler.LegendPosition.OutsideS);
        styler.setAvailableSpaceFill(0.8);
        styler.setOverlapped(false);
    }


    @Override
    public void draw(PieChartConfiguration pieChartConfiguration) {
        PieChart chart = new PieChartBuilder()
                .width(1000)
                .height(800)
                .title(pieChartConfiguration.title())
                .build();

        style(chart);

        for (Map.Entry<String, Double> macronutrientEntry : pieChartConfiguration.chartData().entrySet()) {
            if (macronutrientEntry.getValue() > 0) {
                chart.addSeries(macronutrientEntry.getKey(), macronutrientEntry.getValue());
            }
        }

        JFrame frame = new SwingWrapper<>(chart).displayChart();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void style(PieChart chart) {
        PieStyler styler = chart.getStyler();
        styler.setLegendVisible(false);
        styler.setLabelType(PieStyler.LabelType.NameAndPercentage);
        styler.setLabelsDistance(1.3);
        styler.setPlotContentSize(0.65);
        chart.getStyler().setLabelsFontColorAutomaticEnabled(false);
    }
}

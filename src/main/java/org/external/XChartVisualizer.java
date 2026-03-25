package org.external;

import com.fmi.myfitnesspal.chart.ChartVisualizer;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.style.CategoryStyler;
import org.knowm.xchart.style.PieStyler;
import org.knowm.xchart.style.Styler;

import javax.swing.JFrame;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class XChartVisualizer implements ChartVisualizer {

    public void drawPieChart(String windowTitle, Map<String, Double> chartData) {

        PieChart chart = new PieChartBuilder()
                .width(1000)
                .height(800)
                .title(windowTitle)
                .build();

        stylePieChart(chart);

        for (Map.Entry<String, Double> entry : chartData.entrySet()) {
            if (entry.getValue() > 0) {
                chart.addSeries(entry.getKey(), entry.getValue());
            }
        }

        JFrame frame = new SwingWrapper<>(chart).displayChart();

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public void stylePieChart(PieChart chart) {
        PieStyler styler = chart.getStyler();

        styler.setLegendVisible(false);
        styler.setLabelType(PieStyler.LabelType.NameAndPercentage);
        styler.setLabelsDistance(1.3);
        styler.setPlotContentSize(0.65);
        chart.getStyler().setLabelsFontColorAutomaticEnabled(false);
    }

    @Override
    public void drawBarChart(String title,
                             Map<LocalDate, Double> targetBarChartData,
                             Map<LocalDate, Double> actualBarChartData) {

        CategoryChart chart = new CategoryChartBuilder()
                .width(1000)
                .height(800)
                .title(title)
                .xAxisTitle("Days of the Week")
                .yAxisTitle("Calories")
                .build();

        styleBarChart(chart);


        List<String> displayedDates = new ArrayList<>();
        for (LocalDate date : targetBarChartData.keySet()) {
            displayedDates.add(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }
        List<Double> targetCaloriesByDate = new ArrayList<>(targetBarChartData.values());
        List<Double> actualCaloriesByDate = new ArrayList<>(actualBarChartData.values());

        chart.addSeries("Target intake", displayedDates, targetCaloriesByDate);
        chart.addSeries("Actual Intake", displayedDates, actualCaloriesByDate);

        JFrame frame = new SwingWrapper<>(chart).displayChart();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void styleBarChart(CategoryChart chart) {
        CategoryStyler styler = chart.getStyler();
        styler.setLegendPosition(Styler.LegendPosition.OutsideS);
        styler.setAvailableSpaceFill(0.8);
        styler.setOverlapped(false);
    }




}

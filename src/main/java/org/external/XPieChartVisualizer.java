package org.external;

import com.fmi.myfitnesspal.charts.PieChartVisualizer;

import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.SwingWrapper;

import org.knowm.xchart.style.PieStyler;

import javax.swing.JFrame;
import java.util.Map;

public final class XPieChartVisualizer implements PieChartVisualizer {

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

}

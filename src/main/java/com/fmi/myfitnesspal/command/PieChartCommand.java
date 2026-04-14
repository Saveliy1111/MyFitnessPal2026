package com.fmi.myfitnesspal.command;

import com.fmi.myfitnesspal.chart.PieChartVisualizer;
import com.fmi.myfitnesspal.chart.dataholder.PieChartConfiguration;
import com.fmi.myfitnesspal.chart.strategy.PieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;


public final class PieChartCommand implements ExecutableCommand {
    private final String commandName;
    private final PieChartVisualizer chartVisualizer;

    private final PieChartStrategy pieChartStrategy;


    public PieChartCommand(
            String commandName,
            PieChartVisualizer chartVisualizer,
            PieChartStrategy pieChartStrategy) {

        this.commandName = commandName;
        this.chartVisualizer = chartVisualizer;
        this.pieChartStrategy = pieChartStrategy;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        try {
            Map<String, Double> pieChartData = pieChartStrategy.extractPieChartData(arguments);
            String pieChartTitle = pieChartStrategy.generatePieChartTitle(arguments);

            PieChartConfiguration pieChartConfiguration = new PieChartConfiguration(pieChartTitle, pieChartData);
            chartVisualizer.draw(pieChartConfiguration);

            return SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;
        } catch (InvalidCommandException exception) {
            return exception.getMessage();
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        }
    }

    @Override
    public String name() {
        return commandName;
    }

    @Override
    public String getHelp() {
        return "Usage: " + commandName + " <date> or <weekNumber> or <weekNumber> + <year>";
    }
}

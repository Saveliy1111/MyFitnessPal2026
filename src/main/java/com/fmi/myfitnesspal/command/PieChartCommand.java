package com.fmi.myfitnesspal.command;

import com.fmi.myfitnesspal.chart.PieChartVisualizer;
import com.fmi.myfitnesspal.chart.chartdataholder.PieChartConfiguration;
import com.fmi.myfitnesspal.chart.chartstrategy.PieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;


public final class PieChartCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;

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
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        String input = arguments.get(0);

        try {
            Map<String, Double> pieChartData = pieChartStrategy.extractPieChartData(input);
            String pieChartTitle = pieChartStrategy.generatePieChartTitle(input);

            PieChartConfiguration pieChartConfiguration = new PieChartConfiguration(pieChartTitle, pieChartData);
            chartVisualizer.draw(pieChartConfiguration);

            return SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;
        } catch (InvalidCommandException exception) {
            return exception.getMessage();
        }
    }

    @Override
    public String name() {
        return commandName;
    }

    @Override
    public String getHelp() {
        return "Usage: " + commandName + " <date> or <week>";
    }
}

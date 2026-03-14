package com.fmi.myfitnesspal.command;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_CHART_MESSAGE;

public abstract class AbstractPieChartCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;
    protected final ChartVisualizer chartVisualizer;

    public AbstractPieChartCommand(ChartVisualizer chartVisualizer) {
        this.chartVisualizer = chartVisualizer;
    }

    /**
     * Executes the command with the given arguments.
     *
     * @param arguments a list of string arguments for the command
     * @return the result of executing the command
     * @throws InvalidCommandException if the command execution fails due to invalid arguments or other reasons
     */
    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);
        String input = arguments.get(0);

        LocalDate baseDate = parseInputToDate(input);

        try {
            Map<String, Double> chartData = getChartData(baseDate);

            chartVisualizer.drawPieChart(getChartTitle(input, baseDate), chartData);
            return SUCCESSFULLY_CREATED_CHART_MESSAGE + input;

        } catch (IllegalArgumentException e) {
            return GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE;
        }

    }

    protected abstract LocalDate parseInputToDate(String input) throws InvalidCommandException;
    protected abstract Map<String, Double> getChartData(LocalDate baseDate);
    protected abstract String getChartTitle(String input, LocalDate baseDate);
}

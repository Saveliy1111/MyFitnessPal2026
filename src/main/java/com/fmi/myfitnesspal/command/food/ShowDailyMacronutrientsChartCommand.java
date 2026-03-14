package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.command.AbstractPieChartCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_MACRONUTRIENT_CHART_MESSAGE;

public final class ShowDailyMacronutrientsChartCommand extends AbstractPieChartCommand {
    private static final String COMMAND_NAME = "show-daily-macronutrients-chart-prototype";
    private final FoodDiary foodDiary;

    public ShowDailyMacronutrientsChartCommand(FoodDiary foodDiary, ChartVisualizer chartVisualizer) {
        super(chartVisualizer);
        this.foodDiary = foodDiary;
    }

    @Override
    protected LocalDate parseInputToDate(String input) throws InvalidCommandException {
        return parseDate(input);
    }

    @Override
    protected Map<String, Double> getChartData(LocalDate baseDate) {
        Map<String, Double> chartData = new LinkedHashMap<>();
        chartData.put("protein", foodDiary.getDailyProteinByDate(baseDate));
        chartData.put("carbs", foodDiary.getDailyCarbsByDate(baseDate));
        chartData.put("fats", foodDiary.getDailyFatsByDate(baseDate));
        return chartData;
    }

    @Override
    protected String getChartTitle(String input, LocalDate baseDate) {
        return "Daily Macronutrient Intake (" + input + ")";
    }

    @Override
    protected String getSuccessMessage(String input) {
        return SUCCESSFULLY_CREATED_MACRONUTRIENT_CHART_MESSAGE + input;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <date>";
    }
}

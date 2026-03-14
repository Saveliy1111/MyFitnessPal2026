package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.command.AbstractPieChartCommand;
import com.fmi.myfitnesspal.command.utility.CommandUtilities;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_MACRONUTRIENT_CHART_MESSAGE;

public final class ShowWeeklyMacronutrientsChartCommand extends AbstractPieChartCommand {
    private static final String COMMAND_NAME = "show-weekly-macronutrients-chart";
    private final FoodDiary foodDiary;

    public ShowWeeklyMacronutrientsChartCommand(FoodDiary foodDiary, ChartVisualizer chartVisualizer) {
        super(chartVisualizer);
        this.foodDiary = foodDiary;
    }

    @Override
    protected LocalDate parseInputToDate(String input) throws InvalidCommandException {
        return resolveMondayDateFrom(input);
    }

    @Override
    protected Map<String, Double> getChartData(LocalDate baseDate) {
        Map<String, Double> chartData = new LinkedHashMap<>();
        double weeklyProtein = 0;
        double weeklyCarbs = 0;
        double weeklyFats = 0;

        LocalDate currentWeekDay = baseDate;

        for (int dayCounter = 0; dayCounter < 7; dayCounter++) {
            try {
                weeklyProtein += foodDiary.getDailyProteinByDate(currentWeekDay);
                weeklyCarbs += foodDiary.getDailyCarbsByDate(currentWeekDay);
                weeklyFats += foodDiary.getDailyFatsByDate(currentWeekDay);
            } catch (IllegalArgumentException e) {
                System.out.println(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE);
            }
            currentWeekDay = currentWeekDay.plusDays(1);
        }

        if (weeklyProtein == 0 && weeklyCarbs == 0 && weeklyFats == 0) {
            throw new IllegalArgumentException(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE);
        }

        chartData.put("protein", weeklyProtein);
        chartData.put("carbs", weeklyCarbs);
        chartData.put("fats", weeklyFats);
        return chartData;
    }

    @Override
    protected String getChartTitle(String input, LocalDate mondayDate) {
        LocalDate sundayDate = mondayDate.plusDays(6);
        String weekStartString = mondayDate.format(CommandUtilities.DATE_FORMATTER);
        String weekEndString = sundayDate.format(CommandUtilities.DATE_FORMATTER);

        return "Weekly Macronutrient Intake (" + weekStartString + " - " + weekEndString + ")";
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
        return "Usage: " + COMMAND_NAME + " <weekNumber> or <date>";
    }
}

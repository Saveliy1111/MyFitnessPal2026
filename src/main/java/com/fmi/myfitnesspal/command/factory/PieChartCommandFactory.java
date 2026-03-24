package com.fmi.myfitnesspal.command.factory;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.chart.strategy.DailyCaloriesPieChartStrategy;
import com.fmi.myfitnesspal.chart.strategy.DailyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.chart.strategy.WeeklyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.PieChartCommand;
import com.fmi.myfitnesspal.food.FoodDiary;

public final class PieChartCommandFactory {

    private static final String DAILY_CALORIES_PIE_CHART_COMMAND_NAME = "show-daily-calories-chart";
    private static final String DAILY_MACROS_PIE_CHART_COMMAND_NAME = "show-daily-macronutrients-chart";
    private static final String WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME = "show-weekly-macronutrients-chart";

    private PieChartCommandFactory() {
    }

    public static ExecutableCommand createDailyCaloriesCommand(FoodDiary foodDiary,
                                                               ChartVisualizer chartVisualizer) {
        return new PieChartCommand(
                DAILY_CALORIES_PIE_CHART_COMMAND_NAME,
                chartVisualizer,
                foodDiary,
                new DailyCaloriesPieChartStrategy(foodDiary)
        );
    }

    public static ExecutableCommand createDailyMacronutrientsCommand(FoodDiary foodDiary,
                                                                     ChartVisualizer chartVisualizer) {
        return new PieChartCommand(
                DAILY_MACROS_PIE_CHART_COMMAND_NAME,
                chartVisualizer,
                foodDiary,
                new DailyMacronutrientsPieChartStrategy(foodDiary)
        );
    }

    public static ExecutableCommand createWeeklyMacronutrientsCommand(FoodDiary foodDiary,
                                                                      ChartVisualizer chartVisualizer) {
        return new PieChartCommand(
                WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME,
                chartVisualizer,
                foodDiary,
                new WeeklyMacronutrientsPieChartStrategy(foodDiary)
        );
    }
}

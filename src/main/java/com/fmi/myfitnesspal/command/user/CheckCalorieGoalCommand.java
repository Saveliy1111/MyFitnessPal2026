package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.charts.BarChartVisualizer;
import com.fmi.myfitnesspal.charts.chart_data_holders.BarChartConfiguration;
import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.utility.calorie_reports.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.utility.calorie_reports.WeeklyCalorieReportData;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserHolder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.getShortNameOfDayOfWeek;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class CheckCalorieGoalCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "check-calorie-goal";
    private static final String CHART_TITLE = "Weekly Calorie Intake";

    private final FoodDiary foodDiary;
    private final UserHolder userHolder;
    private final BarChartVisualizer chartVisualizer;
    private final CalorieReportFormatter calorieReportFormatter;

    public CheckCalorieGoalCommand(FoodDiary foodDiary, UserHolder userHolder,
                                   BarChartVisualizer chartVisualizer, CalorieReportFormatter calorieReportFormatter) {
        this.foodDiary = foodDiary;
        this.userHolder = userHolder;
        this.chartVisualizer = chartVisualizer;
        this.calorieReportFormatter = calorieReportFormatter;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        User user = getValidUserOrThrow();
        int dailyCaloriesGoal = user.dailyCalorieGoal();

        LocalDate mondayDate = resolveMondayDateFrom(arguments.get(0));
        Map<LocalDate, Double> weeklyCaloriesBreakdown = foodDiary.getWeeklyCaloriesBreakdownByDate(mondayDate);

        displayBarChart(weeklyCaloriesBreakdown, dailyCaloriesGoal);

        WeeklyCalorieReportData reportData = new WeeklyCalorieReportData(weeklyCaloriesBreakdown, dailyCaloriesGoal);
        return calorieReportFormatter.generateReport(reportData);
    }

    private User getValidUserOrThrow() throws InvalidCommandException {
        User user = userHolder.getUser();
        if (user == null || user.dailyCalorieGoal() == null) {
            throw new InvalidCommandException("Please set a calorie goal first using 'set-calorie-goal'.");
        }
        return user;
    }

    private void displayBarChart(Map<LocalDate, Double> weeklyCaloriesBreakdown, int dailyCaloriesGoal) {
        List<String> daysOfWeek = new ArrayList<>();
        List<Double> targetCalorieIntakeData = new ArrayList<>();
        List<Double> actualCalorieIntakeData = new ArrayList<>();

        for (Map.Entry<LocalDate, Double> dailyCalorieEntry : weeklyCaloriesBreakdown.entrySet()) {
           LocalDate dayEntry = dailyCalorieEntry.getKey();
            String dayName = getShortNameOfDayOfWeek(dayEntry);

            daysOfWeek.add(dayName);
            targetCalorieIntakeData.add((double) dailyCaloriesGoal);
            actualCalorieIntakeData.add(dailyCalorieEntry.getValue());
        }

        BarChartConfiguration barChartConfiguration = new BarChartConfiguration(
                CHART_TITLE,
                "Days of the Week",
                "Calories",
                daysOfWeek,
                "Target Calorie Intake",
                targetCalorieIntakeData,
                "Actual Calorie Intake",
                actualCalorieIntakeData
        );

        chartVisualizer.drawBarChart(barChartConfiguration);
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

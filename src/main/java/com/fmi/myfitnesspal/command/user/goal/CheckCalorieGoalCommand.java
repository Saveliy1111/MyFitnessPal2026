package com.fmi.myfitnesspal.command.user.goal;

import com.fmi.myfitnesspal.chart.BarChartVisualizer;
import com.fmi.myfitnesspal.chart.dataholder.BarChartConfiguration;
import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.command.utility.caloriereport.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.utility.caloriereport.WeeklyCalorieReportData;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserSessionManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.getShortNameOfDayOfWeek;

public final class CheckCalorieGoalCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "check-calorie-goal";
    private static final String CHART_TITLE = "Weekly Calorie Intake";

    private final FoodDiary foodDiary;
    private final UserSessionManager userSessionManager;
    private final BarChartVisualizer chartVisualizer;
    private final CalorieReportFormatter calorieReportFormatter;
    private final WeekDateParser weekDateParser;

    public CheckCalorieGoalCommand(FoodDiary foodDiary, UserSessionManager userSessionManager,
                                   BarChartVisualizer chartVisualizer, CalorieReportFormatter calorieReportFormatter,
                                   WeekDateParser weekDateParser) {
        this.foodDiary = foodDiary;
        this.userSessionManager = userSessionManager;
        this.chartVisualizer = chartVisualizer;
        this.calorieReportFormatter = calorieReportFormatter;
        this.weekDateParser = weekDateParser;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        LocalDate mondayDate = weekDateParser.parseMonday(arguments);

        User user = getValidUserOrThrow();
        int dailyCaloriesGoal = user.getDailyCalorieGoal().get();

        Map<LocalDate, Double> weeklyCaloriesBreakdown = foodDiary.getWeeklyCaloriesBreakdownByDate(mondayDate);

        displayBarChart(weeklyCaloriesBreakdown, dailyCaloriesGoal);

        WeeklyCalorieReportData reportData = new WeeklyCalorieReportData(weeklyCaloriesBreakdown, dailyCaloriesGoal);
        return calorieReportFormatter.generateReport(reportData);
    }

    private User getValidUserOrThrow() throws InvalidCommandException {
        User user = userSessionManager.getCurrentUser();
        if (user == null || user.getDailyCalorieGoal().isEmpty()) {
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

        chartVisualizer.draw(barChartConfiguration);
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <date> or <weekNumber> or <weekNumber> + <year>";
    }
}

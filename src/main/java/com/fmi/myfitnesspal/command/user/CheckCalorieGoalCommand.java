package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.utility.CalorieReportFormatter;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserHolder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.resolveMondayDateFrom;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class CheckCalorieGoalCommand implements ExecutableCommand {

    private static final int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "check-calorie-goal";
    private static final String CHART_TITLE = "Weekly Calorie Intake";
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);

    private final FoodDiary foodDiary;
    private final UserHolder userHolder;
    private final ChartVisualizer chartVisualizer;

    public CheckCalorieGoalCommand(FoodDiary foodDiary, UserHolder userHolder, ChartVisualizer chartVisualizer) {
        this.foodDiary = foodDiary;
        this.userHolder = userHolder;
        this.chartVisualizer = chartVisualizer;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        User user = getValidUserOrThrow();
        int dailyCaloriesGoal = user.dailyCalorieGoal();

        LocalDate mondayDate = resolveMondayDateFrom(arguments.get(0));
        Map<LocalDate, Double> weeklyBreakdown = foodDiary.getWeeklyCaloriesBreakdownByDate(mondayDate);

        displayBarChart(weeklyBreakdown, dailyCaloriesGoal);
        return CalorieReportFormatter.generateReport(weeklyBreakdown, dailyCaloriesGoal);
    }

    private User getValidUserOrThrow() throws InvalidCommandException {
        User user = userHolder.getUser();
        if (user == null || user.dailyCalorieGoal() == null) {
            throw new InvalidCommandException("Please set a calorie goal first using 'set-calorie-goal'.");
        }
        return user;
    }

    private void displayBarChart(Map<LocalDate, Double> weeklyBreakdown, int dailyGoal) {
        Map<LocalDate, Double> targetData = new LinkedHashMap<>();

        for (LocalDate date : weeklyBreakdown.keySet()) {
            targetData.put(date, (double) dailyGoal);
        }

        chartVisualizer.drawBarChart(CHART_TITLE, targetData, weeklyBreakdown);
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

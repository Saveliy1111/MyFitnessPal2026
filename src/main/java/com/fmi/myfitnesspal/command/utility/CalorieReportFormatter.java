package com.fmi.myfitnesspal.command.utility;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

public final class CalorieReportFormatter {

    private CalorieReportFormatter() {
    }

    public static String generateReport(Map<LocalDate, Double> weeklyCaloriesBreakdown, int dailyCaloriesGoal) {
        double totalActualCalories = calculateTotalCalories(weeklyCaloriesBreakdown);
        int targetWeeklyCalories = dailyCaloriesGoal * 7;

        double weeklyDifference = totalActualCalories - targetWeeklyCalories;
        long averageDailyDifference = Math.round(weeklyDifference / 7.0);

        StringBuilder report = new StringBuilder();

        long absoluteDifference = Math.abs(averageDailyDifference);
        String relationKeyword = averageDailyDifference > 0 ? "more" : "less";
        report.append(String.format("This week you had on average %d kcal %s than your %d kcal goal.%n%n",
                absoluteDifference, relationKeyword, dailyCaloriesGoal));

        appendTable(report, weeklyCaloriesBreakdown, dailyCaloriesGoal);

        return report.toString();
    }

    private static double calculateTotalCalories(Map<LocalDate, Double> breakdown) {
        return breakdown.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    private static void appendTable(StringBuilder report,
                                    Map<LocalDate, Double> weeklyCalorieBreakdown,
                                    int dailyCaloriesGoal) {
        StringBuilder headerRow = new StringBuilder();
        StringBuilder valuesRow = new StringBuilder();

        for (Map.Entry<LocalDate, Double> dailyCalorieEntry : weeklyCalorieBreakdown.entrySet()) {

            String dayOfWeekName
                    = dailyCalorieEntry.getKey().getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            long actualCalories = Math.round(dailyCalorieEntry.getValue());
            long differenceFromGoalCalories = actualCalories - dailyCaloriesGoal;

            String diffString = differenceFromGoalCalories > 0
                    ? "+" + differenceFromGoalCalories : String.valueOf(differenceFromGoalCalories);

            String cellContent = String.format("%d (%s)", actualCalories, diffString);

            headerRow.append(String.format("%-15s", dayOfWeekName));
            valuesRow.append(String.format("%-15s", cellContent));
        }

        report.append(headerRow).append(System.lineSeparator());
        report.append(valuesRow).append(System.lineSeparator());
    }
}

package com.fmi.myfitnesspal.command.utility.calorie_reports;

import java.time.LocalDate;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.getShortNameOfDayOfWeek;

public final class CalorieReportFormatter {

    public String generateReport(WeeklyCalorieReportData reportData) {
        StringBuilder report = new StringBuilder();

        report.append(String.format("This week you had on average %d kcal %s than your %d kcal goal.%n%n",
                reportData.absoluteDifference(),
                reportData.relationKeyword(),
                reportData.dailyCaloriesGoal()));

        appendTable(report, reportData);

        return report.toString();
    }

    private void appendTable(StringBuilder report, WeeklyCalorieReportData reportData) {
        StringBuilder headerRow = new StringBuilder();
        StringBuilder valuesRow = new StringBuilder();

        for (Map.Entry<LocalDate, Double> dailyCalorieEntry : reportData.weeklyCaloriesBreakdown().entrySet()) {

            String dayOfWeekName = getShortNameOfDayOfWeek(dailyCalorieEntry.getKey());

            long actualCalories = Math.round(dailyCalorieEntry.getValue());
            long differenceFromGoalCalories = actualCalories - reportData.dailyCaloriesGoal();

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

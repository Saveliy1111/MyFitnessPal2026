package com.fmi.myfitnesspal.command.utility.calorie_reports;

import java.time.LocalDate;
import java.util.Map;

public record WeeklyCalorieReportData(
        Map<LocalDate, Double> weeklyCaloriesBreakdown,
        int dailyCaloriesGoal
) {

    public double totalActualCalories() {
        double totalCalories = 0;
        for (Double dailyCalories : weeklyCaloriesBreakdown.values()) {
            totalCalories += dailyCalories;
        }
        return totalCalories;
    }

    public long averageDailyDifference() {
        int targetWeeklyCalories = dailyCaloriesGoal * 7;
        double weeklyDifference = totalActualCalories() - targetWeeklyCalories;
        return Math.round(weeklyDifference / 7.0);
    }

    public long absoluteDifference() {
        return Math.abs(averageDailyDifference());
    }

    public String relationKeyword() {
        return averageDailyDifference() > 0 ? "more" : "less";
    }
}

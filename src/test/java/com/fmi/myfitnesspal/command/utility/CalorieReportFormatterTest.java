package com.fmi.myfitnesspal.command.utility;

import com.fmi.myfitnesspal.command.utility.calorie_reports.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.utility.calorie_reports.WeeklyCalorieReportData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalorieReportFormatterTest {

    @Test
    void testGenerateReportWithMoreCaloriesThanGoal() {
        int dailyCaloriesGoal = 2000;
        LocalDate monday = LocalDate.of(2026, 3, 16); // 16 Март 2026 е Понеделник
        Map<LocalDate, Double> weeklyCalorieBreakdown = new LinkedHashMap<>();


        weeklyCalorieBreakdown.put(monday, 2500.0);
        weeklyCalorieBreakdown.put(monday.plusDays(1), 2000.0);
        weeklyCalorieBreakdown.put(monday.plusDays(2), 1500.0);
        weeklyCalorieBreakdown.put(monday.plusDays(3), 2100.0);
        weeklyCalorieBreakdown.put(monday.plusDays(4), 2100.0);
        weeklyCalorieBreakdown.put(monday.plusDays(5), 2500.0);
        weeklyCalorieBreakdown.put(monday.plusDays(6), 2000.0);



        CalorieReportFormatter formatter = new CalorieReportFormatter();
        WeeklyCalorieReportData reportData = new WeeklyCalorieReportData(weeklyCalorieBreakdown, dailyCaloriesGoal);

        String resultReport = formatter.generateReport(reportData);
        String expectedReport =
                "This week you had on average 100 kcal more than your 2000 kcal goal.\n\n"
                        + "Mon            Tue            Wed            Thu            "
                        + "Fri            Sat            Sun            \n"
                        + "2500 (+500)    2000 (0)       1500 (-500)    2100 (+100)    "
                        + "2100 (+100)    2500 (+500)    2000 (0)       \n";

        assertEquals(expectedReport.replace("\r\n", "\n"),
                resultReport.replace("\r\n", "\n"));
    }
}

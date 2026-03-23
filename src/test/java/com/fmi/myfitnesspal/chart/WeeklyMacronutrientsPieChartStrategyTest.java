package com.fmi.myfitnesspal.chart;

import com.fmi.myfitnesspal.chart.strategy.WeeklyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WeeklyMacronutrientsPieChartStrategyTest {
    @Mock
    private FoodDiary diaryMock;

    @InjectMocks
    private WeeklyMacronutrientsPieChartStrategy weeklyMacronutrientsStrategy;

    @Test
    void testExtractPieChartDataWithValidArguments() throws InvalidCommandException {
        String inputDate = "02.04.2024";
        double protein = 100.0;
        double carbs = 150.0;
        double fats = 50.0;

        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenReturn(protein);
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class))).thenReturn(carbs);
        when(diaryMock.getDailyFatsByDate(any(LocalDate.class))).thenReturn(fats);

        Map<String, Double> chartDataResult = weeklyMacronutrientsStrategy.extractPieChartData(inputDate, diaryMock);

        assertEquals(3, chartDataResult.size(), "Map should contain exactly 3 entries.");
        assertEquals(protein * 7, chartDataResult.get("protein"));
        assertEquals(carbs * 7, chartDataResult.get("carbs"));
        assertEquals(fats * 7, chartDataResult.get("fats"));

        verify(diaryMock, times(7)).getDailyProteinByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyCarbsByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyFatsByDate(any(LocalDate.class));
    }

    @Test
    void testExtractPieChartDataWithInvalidDate() {
        assertThrows(InvalidCommandException.class,
                () -> weeklyMacronutrientsStrategy.extractPieChartData("invalid date", diaryMock));
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExtractPieChartDataWithNoFoodAddedOnGivenWeek() throws InvalidCommandException {
        String inputDate = "23.03.2026";

        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenThrow(IllegalArgumentException.class);

        assertThrows(IllegalArgumentException.class,
                () -> weeklyMacronutrientsStrategy.extractPieChartData(inputDate, diaryMock));
    }

    @Test
    void testGenerateTitleShouldReturnCorrectlyFormattedTitle() throws InvalidCommandException {
        String input = "23.03.2026";

        String title = weeklyMacronutrientsStrategy.generatePieChartTitle(input);

        assertEquals("Weekly macronutrient chart for (23.03.2026 - 29.03.2026)", title);
    }
}

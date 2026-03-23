package com.fmi.myfitnesspal.chart;

import com.fmi.myfitnesspal.chart.strategy.DailyCaloriesPieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DailyCaloriesPieChartStrategyTest {
    @Mock
    private FoodDiary diaryMock;

    @InjectMocks
    private DailyCaloriesPieChartStrategy dailyCaloriesStrategy;

    @Test
    void testExtractPieChartDataWithValidArguments() throws InvalidCommandException {
        String inputDate = "20.03.2026";
        LocalDate parsedDate = parseDate(inputDate);

        double breakfastCalories = 400.0;
        double lunchCalories = 600.0;
        double dinnerCalories = 500.0;
        double snackCalories = 200.0;

        when(diaryMock.getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.BREAKFAST))
                .thenReturn(breakfastCalories);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.LUNCH))
                .thenReturn(lunchCalories);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.DINNER))
                .thenReturn(dinnerCalories);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.SNACKS))
                .thenReturn(snackCalories);

        Map<String, Double> chartDataResult = dailyCaloriesStrategy.extractPieChartData(inputDate, diaryMock);

        assertEquals(4, chartDataResult.size(), "Map should contain exactly 4 entries.");
        assertEquals(breakfastCalories, chartDataResult.get(EatingTime.BREAKFAST.name()));
        assertEquals(lunchCalories, chartDataResult.get(EatingTime.LUNCH.name()));
        assertEquals(dinnerCalories, chartDataResult.get(EatingTime.DINNER.name()));
        assertEquals(snackCalories, chartDataResult.get(EatingTime.SNACKS.name()));

        verify(diaryMock, times(1))
                .getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.BREAKFAST);
        verify(diaryMock, times(1))
                .getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.LUNCH);
        verify(diaryMock, times(1))
                .getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.DINNER);
        verify(diaryMock, times(1))
                .getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.SNACKS);
    }

    @Test
    void testExtractPieChartDataWithInvalidDate() {
        assertThrows(InvalidCommandException.class,
                () -> dailyCaloriesStrategy.extractPieChartData("invalid date", diaryMock));
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExtractPieChartDataWithNoFoodAddedOnGivenDate() throws InvalidCommandException {
        String inputDate = "20.03.2026";
        LocalDate parsedDate = parseDate(inputDate);

        when(diaryMock.getDailyCaloriesByDateAndEatingTime(parsedDate, EatingTime.BREAKFAST))
                .thenThrow(IllegalArgumentException.class);

        assertThrows(IllegalArgumentException.class,
                () -> dailyCaloriesStrategy.extractPieChartData(inputDate, diaryMock));
    }

    @Test
    void testGenerateTitleShouldReturnCorrectlyFormattedTitle() throws InvalidCommandException {
        String input = "20.03.2026";

        String title = dailyCaloriesStrategy.generatePieChartTitle(input);

        assertEquals("Daily calories chart for (20.03.2026)", title);
    }
}

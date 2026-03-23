package com.fmi.myfitnesspal.chart;

import com.fmi.myfitnesspal.chart.strategy.DailyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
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
public class DailyMacronutrientsPieChartStrategyTest {
    @Mock
    private FoodDiary diaryMock;

    @InjectMocks
    private DailyMacronutrientsPieChartStrategy dailyMacronutrientsStrategy;

    @Test
    void testExtractPieChartDataWithValidArguments() throws InvalidCommandException {
        String inputDate = "20.03.2026";
        LocalDate parsedDate = parseDate(inputDate);

        double protein = 150.0;
        double carbs = 200.0;
        double fats = 50.0;

        when(diaryMock.getDailyProteinByDate(parsedDate)).thenReturn(protein);
        when(diaryMock.getDailyCarbsByDate(parsedDate)).thenReturn(carbs);
        when(diaryMock.getDailyFatsByDate(parsedDate)).thenReturn(fats);

        Map<String, Double> chartDataResult = dailyMacronutrientsStrategy.extractPieChartData(inputDate, diaryMock);

        assertEquals(3, chartDataResult.size(), "Map should contain exactly 3 entries.");
        assertEquals(protein, chartDataResult.get("protein"));
        assertEquals(carbs, chartDataResult.get("carbs"));
        assertEquals(fats, chartDataResult.get("fats"));

        verify(diaryMock, times(1)).getDailyProteinByDate(parsedDate);
        verify(diaryMock, times(1)).getDailyCarbsByDate(parsedDate);
        verify(diaryMock, times(1)).getDailyFatsByDate(parsedDate);
    }

    @Test
    void testExtractPieChartDataWithInvalidDate() {
        assertThrows(InvalidCommandException.class,
                () -> dailyMacronutrientsStrategy.extractPieChartData("invalid date", diaryMock));
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExtractPieChartDataWithNoFoodAddedOnGivenDate() throws InvalidCommandException {
        String inputDate = "20.03.2026";
        LocalDate parsedDate = parseDate(inputDate);

        when(diaryMock.getDailyProteinByDate(parsedDate)).thenThrow(IllegalArgumentException.class);

        assertThrows(IllegalArgumentException.class,
                () -> dailyMacronutrientsStrategy.extractPieChartData(inputDate, diaryMock));
    }

    @Test
    void testGenerateTitleShouldReturnCorrectlyFormattedTitle() {
        String input = "20.03.2026";

        String title = dailyMacronutrientsStrategy.generatePieChartTitle(input);

        assertEquals("Daily macronutrients chart for (20.03.2026)", title);
    }
}

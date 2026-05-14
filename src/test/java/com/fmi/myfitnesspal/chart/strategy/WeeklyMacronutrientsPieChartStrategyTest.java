package com.fmi.myfitnesspal.chart.strategy;

import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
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

    @Mock
    private WeekDateParser dateParserMock;

    @InjectMocks
    private WeeklyMacronutrientsPieChartStrategy weeklyMacronutrientsStrategy;

    @Test
    void testExtractPieChartDataWithValidArguments() throws InvalidCommandException {
        List<String> arguments = List.of("02.04.2024");
        LocalDate parsedDate = LocalDate.of(2024, 4, 2);

        double protein = 100.0;
        double carbs = 150.0;
        double fats = 50.0;

        when(dateParserMock.parseMonday(arguments)).thenReturn(parsedDate);
        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenReturn(protein);
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class))).thenReturn(carbs);
        when(diaryMock.getDailyFatsByDate(any(LocalDate.class))).thenReturn(fats);

        Map<String, Double> chartDataResult = weeklyMacronutrientsStrategy.extractPieChartData(arguments);

        assertEquals(3, chartDataResult.size(), "Map should contain exactly 3 entries.");
        assertEquals(protein * 7, chartDataResult.get("protein"));
        assertEquals(carbs * 7, chartDataResult.get("carbs"));
        assertEquals(fats * 7, chartDataResult.get("fats"));

        verify(diaryMock, times(7)).getDailyProteinByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyCarbsByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyFatsByDate(any(LocalDate.class));
    }

    @Test
    void testExtractPieChartDataWithInvalidDate() throws InvalidCommandException {
        List<String> invalidArguments = List.of("invalid date");

        when(dateParserMock.parseMonday(invalidArguments)).thenThrow(new InvalidCommandException("Invalid input"));

        assertThrows(InvalidCommandException.class,
                () -> weeklyMacronutrientsStrategy.extractPieChartData(invalidArguments));
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExtractPieChartDataWithNoFoodAddedOnGivenWeek() throws InvalidCommandException {
        List<String> inputArguments = List.of("23.03.2026");
        LocalDate parsedDate = LocalDate.of(2026, 3, 23);

        when(dateParserMock.parseMonday(inputArguments)).thenReturn(parsedDate);
        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenThrow(IllegalArgumentException.class);

        assertThrows(IllegalArgumentException.class,
                () -> weeklyMacronutrientsStrategy.extractPieChartData(inputArguments));
    }

    @Test
    void testGenerateTitleShouldReturnCorrectlyFormattedTitle() throws InvalidCommandException {
        List<String> inputArguments = List.of("23.03.2026");
        LocalDate parsedDate = LocalDate.of(2026, 3, 23);

        when(dateParserMock.parseMonday(inputArguments)).thenReturn(parsedDate);

        String title = weeklyMacronutrientsStrategy.generatePieChartTitle(inputArguments);

        assertEquals("Weekly macronutrient chart for (23.03.2026 - 29.03.2026)", title);
    }
}

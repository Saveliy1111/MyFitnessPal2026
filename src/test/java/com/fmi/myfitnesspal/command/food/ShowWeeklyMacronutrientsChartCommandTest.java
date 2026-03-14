package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_MACRONUTRIENT_CHART_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShowWeeklyMacronutrientsChartCommandTest {
    @Mock
    private FoodDiary diaryMock;
    @Mock
    private ChartVisualizer chartVisualizerMock;

    @InjectMocks
    private ShowWeeklyMacronutrientsChartCommand command;

    @Test
    public void testExecuteValidCommand() throws InvalidCommandException {
        String dateString = "25.05.2026";
        LocalDate date = parseDate(dateString);

        double proteinPerDay = 100;
        double carbsPerDay = 50;
        double fatsPerDay = 30;

        when(diaryMock.getDailyProteinByDate(date)).thenReturn(proteinPerDay);
        when(diaryMock.getDailyCarbsByDate(date)).thenReturn(carbsPerDay);
        when(diaryMock.getDailyFatsByDate(date)).thenReturn(fatsPerDay);

        Map<String, Double> expectedChartData = new LinkedHashMap<>();
        expectedChartData.put("protein", proteinPerDay);
        expectedChartData.put("carbs", carbsPerDay);
        expectedChartData.put("fats", fatsPerDay);

        String expectedTitle = "Weekly Macronutrient Intake (25.05.2026 - 31.05.2026)";
        String result = command.execute(List.of(dateString));

        assertEquals(SUCCESSFULLY_CREATED_MACRONUTRIENT_CHART_MESSAGE + dateString, result);
        verify(chartVisualizerMock).drawPieChart(expectedTitle, expectedChartData);
    }

    @Test
    public void testExecuteThrowsExceptionWhenNoFoodAdded() throws InvalidCommandException {
        when(diaryMock.getDailyProteinByDate(any()))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));

        String result = command.execute(List.of("01.01.2026"));

        assertEquals(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE, result);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteNoProteinAdded() throws InvalidCommandException {
        when(diaryMock.getDailyProteinByDate(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));

        String result = command.execute(List.of("01.01.2026"));

        assertEquals(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE, result);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteNoCarbsAdded() throws InvalidCommandException {
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));

        String result = command.execute(List.of("01.01.2026"));

        assertEquals(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE, result);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteNoFatsAdded() throws InvalidCommandException {
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));

        String result = command.execute(List.of("01.01.2026"));

        assertEquals(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE, result);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteThrowsExceptionWithInvalidDate() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("Invalid input")));
        verifyNoInteractions(diaryMock);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteThrowsExceptionWhenMoreArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("today", "extra arguments")));
        verifyNoInteractions(diaryMock);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteThrowsExceptionWhenLessArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()));
        verifyNoInteractions(diaryMock);
        verifyNoInteractions(chartVisualizerMock);
    }
}

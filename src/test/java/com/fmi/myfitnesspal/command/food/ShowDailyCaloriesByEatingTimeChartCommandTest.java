package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.EatingTime;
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
import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_CALORIE_CHART_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShowDailyCaloriesByEatingTimeChartCommandTest {
    @Mock
    private FoodDiary diaryMock;
    @Mock
    private ChartVisualizer chartVisualizerMock;

    @InjectMocks
    private ShowDailyCaloriesByEatingTimeChartCommand command;


    @Test
    public void testExecuteValidCommand() throws InvalidCommandException {
        String dateString = "25.05.2026";
        LocalDate date = parseDate(dateString);

        when(diaryMock.getDailyCaloriesByDateAndEatingTime(date, EatingTime.BREAKFAST)).thenReturn(400.0);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(date, EatingTime.LUNCH)).thenReturn(700.0);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(date, EatingTime.DINNER)).thenReturn(500.0);
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(date, EatingTime.SNACKS)).thenReturn(150.0);


        Map<String, Double> expectedChartData = new LinkedHashMap<>();
        expectedChartData.put("BREAKFAST", 400.0);
        expectedChartData.put("LUNCH", 700.0);
        expectedChartData.put("DINNER", 500.0);
        expectedChartData.put("SNACKS", 150.0);

        String expectedTitle = "Calorie Intake By Eating Time (25.05.2026)";
        String result = command.execute(List.of(dateString));


        assertEquals(SUCCESSFULLY_CREATED_CALORIE_CHART_MESSAGE + dateString, result);
        verify(chartVisualizerMock).drawPieChart(expectedTitle, expectedChartData);
    }

    @Test
    public void testExecuteWithNoFoodAdded() throws InvalidCommandException {
        when(diaryMock.getDailyCaloriesByDateAndEatingTime(any(LocalDate.class), any(EatingTime.class)))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));

        String result = command.execute(List.of("01.01.2026"));

        assertEquals(NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE, result);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    public void testExecuteThrowsExceptionWithInvalidDate() throws InvalidCommandException {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("Invalid date")));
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

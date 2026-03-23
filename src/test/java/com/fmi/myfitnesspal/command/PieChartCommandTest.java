package com.fmi.myfitnesspal.command;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.chart.strategy.PieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class PieChartCommandTest {

    private static final String COMMAND_NAME = "test-pie-chart-command";

    @Mock
    private ChartVisualizer chartVisualizerMock;

    @Mock
    private FoodDiary foodDiaryMock;

    @Mock
    private PieChartStrategy pieChartStrategyMock;

    private PieChartCommand pieChartCommand;

    @BeforeEach
    void setUp() {
        pieChartCommand = new PieChartCommand(
                COMMAND_NAME,
                chartVisualizerMock,
                foodDiaryMock,
                pieChartStrategyMock
        );
    }

    @Test
    void testExecuteWithValidArguments() throws InvalidCommandException {
        String inputDate = "20.03.2026";

        Map<String, Double> dummyChartData = Map.of("protein", 150.0);
        String dummyTitle = "Test Chart Title";

        when(pieChartStrategyMock.extractPieChartData(inputDate, foodDiaryMock)).thenReturn(dummyChartData);
        when(pieChartStrategyMock.generatePieChartTitle(inputDate)).thenReturn(dummyTitle);

        String resultMessage = pieChartCommand.execute(List.of(inputDate));

        assertEquals(SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE, resultMessage);

        verify(pieChartStrategyMock, times(1)).extractPieChartData(inputDate, foodDiaryMock);
        verify(pieChartStrategyMock, times(1)).generatePieChartTitle(inputDate);
        verify(chartVisualizerMock, times(1)).drawPieChart(dummyTitle, dummyChartData);
    }

    @Test
    void testExecuteThrowsExceptionWhenLessArguments() {
        assertThrows(InvalidCommandException.class, () -> pieChartCommand.execute(List.of()));

        verifyNoInteractions(pieChartStrategyMock);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenMoreArguments() {
        assertThrows(InvalidCommandException.class, () -> pieChartCommand.execute(List.of("argument1", "argument2")));

        verifyNoInteractions(pieChartStrategyMock);
        verifyNoInteractions(chartVisualizerMock);
    }

    @Test
    void testExecuteWhenStrategyThrowsInvalidCommandException() throws InvalidCommandException {
        String inputDate = "20.03.2026";
        String expectedErrorMessage = "Error parsing date";

        when(pieChartStrategyMock.extractPieChartData(inputDate, foodDiaryMock))
                .thenThrow(new InvalidCommandException(expectedErrorMessage));

        String result = pieChartCommand.execute(List.of(inputDate));

        assertEquals(expectedErrorMessage, result);

        verify(chartVisualizerMock, never()).drawPieChart(anyString(), anyMap());
    }
}

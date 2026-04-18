package com.fmi.myfitnesspal.command;

import com.fmi.myfitnesspal.chart.PieChartVisualizer;
import com.fmi.myfitnesspal.chart.dataholder.PieChartConfiguration;
import com.fmi.myfitnesspal.chart.strategy.PieChartStrategy;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class PieChartCommandTest {

    private static final String COMMAND_NAME = "test-pie-chart-command";

    @Mock
    private PieChartVisualizer chartVisualizerMock;

    @Mock
    private PieChartStrategy pieChartStrategyMock;

    private PieChartCommand pieChartCommand;

    @BeforeEach
    void setUp() {
        pieChartCommand = new PieChartCommand(
                COMMAND_NAME,
                chartVisualizerMock,
                pieChartStrategyMock
        );
    }

    @Test
    void testExecuteWithValidArguments() throws InvalidCommandException {
        List<String> arguments = List.of("20.03.2026");

        Map<String, Double> dummyChartData = Map.of("protein", 150.0);
        String dummyTitle = "Test Chart Title";

        when(pieChartStrategyMock.extractPieChartData(arguments)).thenReturn(dummyChartData);
        when(pieChartStrategyMock.generatePieChartTitle(arguments)).thenReturn(dummyTitle);

        String resultMessage = pieChartCommand.execute(arguments);

        assertEquals(SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE, resultMessage);

        verify(pieChartStrategyMock, times(1)).extractPieChartData(arguments);
        verify(pieChartStrategyMock, times(1)).generatePieChartTitle(arguments);
        PieChartConfiguration expectedConfig = new PieChartConfiguration(dummyTitle, dummyChartData);
        verify(chartVisualizerMock, times(1)).draw(expectedConfig);
    }

    @Test
    void testExecuteWithTwoValidArguments() throws InvalidCommandException {
        List<String> arguments = List.of("12", "2026");

        Map<String, Double> dummyChartData = Map.of("protein", 150.0);
        String dummyTitle = "Test Chart Title";

        when(pieChartStrategyMock.extractPieChartData(arguments)).thenReturn(dummyChartData);
        when(pieChartStrategyMock.generatePieChartTitle(arguments)).thenReturn(dummyTitle);

        String resultMessage = pieChartCommand.execute(arguments);

        assertEquals(SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE, resultMessage);

        verify(pieChartStrategyMock, times(1)).extractPieChartData(arguments);
        verify(pieChartStrategyMock, times(1)).generatePieChartTitle(arguments);
        PieChartConfiguration expectedConfig = new PieChartConfiguration(dummyTitle, dummyChartData);
        verify(chartVisualizerMock, times(1)).draw(expectedConfig);
    }

    @Test
    void testExecuteThrowsExceptionWhenLessArguments() throws InvalidCommandException {
        String expectedError = "Not enough arguments";
        when(pieChartStrategyMock.extractPieChartData(List.of()))
                .thenThrow(new InvalidCommandException(expectedError));

        String result = pieChartCommand.execute(List.of());

        assertEquals(expectedError, result);
        verify(chartVisualizerMock, never()).draw(any());
    }

    @Test
    void testExecuteThrowsExceptionWhenMoreArguments() throws InvalidCommandException {
        List<String> tooManyArgs = List.of("12", "2026", "extra");
        String expectedError = "Too many arguments";
        when(pieChartStrategyMock.extractPieChartData(tooManyArgs))
                .thenThrow(new InvalidCommandException(expectedError));

        String result = pieChartCommand.execute(tooManyArgs);

        assertEquals(expectedError, result);
        verify(chartVisualizerMock, never()).draw(any());
    }

    @Test
    void testExecuteWhenStrategyThrowsInvalidCommandException() throws InvalidCommandException {
        List<String> arguments = List.of("20.03.2026");
        String expectedErrorMessage = "Error parsing date";

        when(pieChartStrategyMock.extractPieChartData(arguments))
                .thenThrow(new InvalidCommandException(expectedErrorMessage));

        String result = pieChartCommand.execute(arguments);

        assertEquals(expectedErrorMessage, result);

        verify(chartVisualizerMock, never()).draw(any(PieChartConfiguration.class));
    }

    @Test
    void testExecuteWhenStrategyThrowsIllegalArgumentException() throws InvalidCommandException {
        List<String> arguments = List.of("20.03.2026");
        String expectedErrorMessage = "No data for this week!";

        when(pieChartStrategyMock.extractPieChartData(arguments))
                .thenThrow(new IllegalArgumentException(expectedErrorMessage));

        String result = pieChartCommand.execute(arguments);

        assertEquals(expectedErrorMessage, result);

        verify(chartVisualizerMock, never()).draw(any(PieChartConfiguration.class));
    }
}

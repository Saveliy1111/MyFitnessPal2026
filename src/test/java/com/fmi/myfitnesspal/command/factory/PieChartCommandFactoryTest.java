package com.fmi.myfitnesspal.command.factory;

import com.fmi.myfitnesspal.chart.ChartVisualizer;
import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class PieChartCommandFactoryTest {

    @Mock
    private FoodDiary diaryMock;

    @Mock
    private ChartVisualizer visualizerMock;

    @Test
    void testCreateDailyCaloriesCommandShouldReturnValidCommand() {
        ExecutableCommand pieChartCommand
                = PieChartCommandFactory.createDailyCaloriesCommand(diaryMock, visualizerMock);

        assertNotNull(pieChartCommand, "The created command should not be null.");
        assertEquals("show-daily-calories-chart", pieChartCommand.name());
    }

    @Test
    void testCreateDailyMacronutrientsCommandShouldReturnValidCommand() {
        ExecutableCommand pieChartCommand
                = PieChartCommandFactory.createDailyMacronutrientsCommand(diaryMock, visualizerMock);

        assertNotNull(pieChartCommand, "The created command should not be null.");
        assertEquals("show-daily-macronutrients-chart", pieChartCommand.name());
    }

    @Test
    void testCreateWeeklyMacronutrientsCommandShouldReturnValidCommand() {
        ExecutableCommand pieChartCommand
                = PieChartCommandFactory.createWeeklyMacronutrientsCommand(diaryMock, visualizerMock);

        assertNotNull(pieChartCommand, "The created command should not be null.");
        assertEquals("show-weekly-macronutrients-chart", pieChartCommand.name());
    }
}

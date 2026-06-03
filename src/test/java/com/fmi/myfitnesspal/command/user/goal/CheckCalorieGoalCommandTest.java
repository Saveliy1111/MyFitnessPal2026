package com.fmi.myfitnesspal.command.user.goal;

import com.fmi.myfitnesspal.chart.BarChartVisualizer;
import com.fmi.myfitnesspal.chart.dataholder.BarChartConfiguration;
import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.command.utility.caloriereport.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.utility.caloriereport.WeeklyCalorieReportData;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.goal.DailyCalorieGoal;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CheckCalorieGoalCommandTest {

    @Mock
    private FoodDiary foodDiaryMock;

    @Mock
    private CurrentSessionUser currentSessionUserMock;

    @Mock
    private BarChartVisualizer chartVisualizerMock;

    @Mock
    private CalorieReportFormatter reportFormatterMock;

    @Mock
    private WeekDateParser weekDateParserMock;

    @InjectMocks
    private CheckCalorieGoalCommand checkCalorieGoalCommand;

    private final Height dummyHeight = new Height(180, LengthMeasurementUnit.CENTIMETER);
    private final Weight dummyWeight = new Weight(80, WeightMeasurementUnit.KILOGRAM);
    private final DailyCalorieGoal dummyCalorieGoal = new DailyCalorieGoal(2000);
    private final UserPassword dummyPassword = UserPassword.fromRawPassword("StrongPass1!");
    private final UserName dummyUsername = new UserName("testUser");

    @Test
    void testExecuteWithValidDataShouldDrawChartAndReturnReport() throws InvalidCommandException {
        User validUser = User.builder(dummyUsername, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .setDailyCalorieGoal(Optional.of(dummyCalorieGoal))
                .build();

        when(currentSessionUserMock.getUser()).thenReturn(validUser);

        LocalDate monday = LocalDate.of(2026, 3, 16);
        Map<LocalDate, Double> mockBreakdown = new LinkedHashMap<>();
        mockBreakdown.put(monday, 2500.0);

        when(foodDiaryMock.getWeeklyCaloriesBreakdownByDate(monday)).thenReturn(mockBreakdown);
        when(weekDateParserMock.parseMonday(anyList())).thenReturn(monday);

        WeeklyCalorieReportData expectedReportData = new WeeklyCalorieReportData(mockBreakdown, 2000);
        when(reportFormatterMock.generateReport(expectedReportData))
                .thenReturn("This week you had on average 500 kcal more...");

        String result = checkCalorieGoalCommand.execute(List.of("16.03.2026"));
        BarChartConfiguration expectedConfig = new BarChartConfiguration(
                "Weekly Calorie Intake",
                "Days of the Week",
                "Calories",
                List.of("Mon"),
                "Target Calorie Intake",
                List.of(2000.0),
                "Actual Calorie Intake",
                List.of(2500.0)
        );

        verify(chartVisualizerMock, times(1)).draw(expectedConfig);
        assertTrue(result.contains("This week you had on average"));
    }

    @Test
    void testExecuteWithNoCalorieGoalShouldThrowException() throws InvalidCommandException {
        when(weekDateParserMock.parseMonday(anyList())).thenReturn(LocalDate.of(2026, 3, 16));

        User userWithoutGoal = User.builder(dummyUsername, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .build();

        when(currentSessionUserMock.getUser()).thenReturn(userWithoutGoal);

        List<String> arguments = List.of("16.03.2026");

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> checkCalorieGoalCommand.execute(arguments));
        assertEquals("Please set a calorie goal first using 'set-calorie-goal'.", exception.getMessage());
        verifyNoInteractions(chartVisualizerMock);
        verifyNoInteractions(foodDiaryMock);
        verifyNoInteractions(reportFormatterMock);
    }

    @Test
    void testExecuteWithNullUserShouldThrowException() throws InvalidCommandException {
        when(weekDateParserMock.parseMonday(anyList())).thenReturn(LocalDate.of(2026, 3, 16));
        when(currentSessionUserMock.getUser()).thenReturn(null);
        List<String> arguments = List.of("16.03.2026");

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> checkCalorieGoalCommand.execute(arguments));
        assertEquals("Please set a calorie goal first using 'set-calorie-goal'.", exception.getMessage());
    }

    @Test
    void testExecuteWithInvalidArgumentsCountShouldThrowException() throws InvalidCommandException {
        when(weekDateParserMock.parseMonday(Collections.emptyList()))
                .thenThrow(new InvalidCommandException("Invalid arguments"));

        assertThrows(InvalidCommandException.class, () -> checkCalorieGoalCommand.execute(Collections.emptyList()));
        verifyNoInteractions(currentSessionUserMock);
        verifyNoInteractions(foodDiaryMock);
        verifyNoInteractions(chartVisualizerMock);
    }
}


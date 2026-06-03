package com.fmi.myfitnesspal.command.user.goal;

import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.goal.CalorieGoalType;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SetCalorieGoalCommandTest {

    @Mock
    private CurrentSessionUser currentSessionUserMock;

    @Mock
    private CalorieIntakeCalculator calorieCalculatorMock;

    @Mock
    private UserPool userPoolMock;

    @InjectMocks
    private SetCalorieGoalCommand setCalorieGoalCommand;

    private final Height dummyHeight = new Height(180, LengthMeasurementUnit.CENTIMETER);
    private final Weight dummyWeight = new Weight(80, WeightMeasurementUnit.KILOGRAM);
    private final UserName dummyUsername = new UserName("testUser");
    private final UserPassword dummyPassword = UserPassword.fromRawPassword("StrongPass1!");

    @Test
    void testExecuteWithValidArgumentsShouldSetGoalAndUpdatePool() throws InvalidCommandException {
        List<String> arguments = List.of("LOSE_WEIGHT");
        User validUser = User.builder(dummyUsername, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .build();

        when(currentSessionUserMock.getUser()).thenReturn(validUser);
        when(calorieCalculatorMock.getTargetCaloriesBy(Sex.MALE, CalorieGoalType.LOSE_WEIGHT)).thenReturn(2000);

        String result = setCalorieGoalCommand.execute(arguments);
        String expectedMessage = "Calorie goal successfully set to 2000 kcal for user testUser.";

        assertEquals(expectedMessage, result);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userPoolMock, times(1)).updateUser(userCaptor.capture());
        User updatedUser = userCaptor.getValue();
        assertEquals(2000, updatedUser.getDailyCalorieGoal().get().dailyCalories());
    }

    @Test
    void testExecuteShouldThrowExceptionWhenNoActiveUserSession() {
        List<String> arguments = List.of("LOSE_WEIGHT");
        when(currentSessionUserMock.getUser()).thenReturn(null);

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> setCalorieGoalCommand.execute(arguments));
        assertEquals("No active user session. Please use 'switch-user' first.", exception.getMessage());
        verifyNoInteractions(calorieCalculatorMock);
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testExecuteShouldThrowExceptionWhenLessArguments() {
        List<String> invalidArguments = Collections.emptyList();

        assertThrows(InvalidCommandException.class, () -> setCalorieGoalCommand.execute(invalidArguments));
        verifyNoInteractions(calorieCalculatorMock);
        verifyNoInteractions(currentSessionUserMock);
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testExecuteShouldThrowInvalidCommandExceptionWhenInvalidGoalType() {
        List<String> arguments = List.of("FLY_IN_SPACE");
        User validUser = User.builder(dummyUsername, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .build();

        when(currentSessionUserMock.getUser()).thenReturn(validUser);

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> setCalorieGoalCommand.execute(arguments));
        assertEquals("Invalid goal type provided. Use a valid GoalType.", exception.getMessage());
        verifyNoInteractions(calorieCalculatorMock);
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testNameShouldReturnCorrectCommandName() {
        assertEquals("set-calorie-goal", setCalorieGoalCommand.name());
    }

    @Test
    void testGetHelpShouldReturnCorrectHelpMessage() {
        String expectedHelp = "Usage: set-calorie-goal <goal>";
        assertEquals(expectedHelp, setCalorieGoalCommand.getHelp());
    }
}

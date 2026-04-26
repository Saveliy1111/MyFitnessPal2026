package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.goal.GoalType;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    @Test
    void testExecuteWithValidArgumentsShouldSetGoalAndUpdatePool() throws InvalidCommandException {
        List<String> arguments = List.of("LOSE_WEIGHT");
        User validUser = new User(new UserName("testUser"), null, null, 25, Sex.MALE, null, null, null);


        when(currentSessionUserMock.getUser()).thenReturn(validUser);
        when(calorieCalculatorMock.getTargetCaloriesBy(Sex.MALE, GoalType.LOSE_WEIGHT)).thenReturn(2000);


        String result = setCalorieGoalCommand.execute(arguments);
        String expectedMessage = "Calorie goal successfully set to 2000 kcal for user testUser.";

        assertEquals(expectedMessage, result);
        assertEquals(2000, validUser.getDailyCalorieGoal());
        verify(userPoolMock, times(1)).updateUser(validUser);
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

        User validUser = new User(new UserName("testUser"), null, null,
                25, Sex.MALE, null, null, null);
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

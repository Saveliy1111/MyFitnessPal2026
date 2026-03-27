package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.user.calorie_intake_calculator.CalorieIntakeCalculator;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserBuilder;
import com.fmi.myfitnesspal.user.UserHolder;
import com.fmi.myfitnesspal.user.goal.GoalType;
import com.fmi.myfitnesspal.user.sex.Sex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SetCalorieGoalCommandTest {

    @Mock
    private UserHolder userHolderMock;

    @Mock
    private CalorieIntakeCalculator calorieCalculatorMock;

    @InjectMocks
    private SetCalorieGoalCommand setCalorieGoalCommand;

    @Test
    void testExecuteWithValidArguments() throws InvalidCommandException {
        List<String> arguments = List.of("MALE", "LOSE_WEIGHT");

        when(calorieCalculatorMock.getTargetCaloriesBy(Sex.MALE, GoalType.LOSE_WEIGHT)).thenReturn(2000);
        when(userHolderMock.getUser()).thenReturn(null);

        String result = setCalorieGoalCommand.execute(arguments);
        User expectedUser = new UserBuilder((User) null)
                .setSex(Sex.MALE)
                .setDailyCalorieGoal(2000)
                .build();

        assertEquals("Calorie goal set to 2000.", result);
        verify(userHolderMock, times(1)).setUser(expectedUser);
    }

    @Test
    void testExecuteShouldThrowExceptionWhenLessArguments() {
        List<String> invalidArguments = Collections.emptyList();

        assertThrows(InvalidCommandException.class, () -> setCalorieGoalCommand.execute(invalidArguments));

        verifyNoInteractions(calorieCalculatorMock);
        verifyNoInteractions(userHolderMock);
    }

    @Test
    void testExecuteShouldThrowInvalidCommandExceptionWhenInvalidSexOrGoal() {
        List<String> arguments = List.of("ALIEN", "LOSE_WEIGHT");

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> setCalorieGoalCommand.execute(arguments));

        assertEquals("Invalid sex or goal type provided.", exception.getMessage());
        verify(userHolderMock, times(0)).setUser(any());
    }

    @Test
    void testNameShouldReturnCorrectCommandName() {
        assertEquals("set-calorie-goal", setCalorieGoalCommand.name());
    }

    @Test
    void testGetHelpShouldReturnCorrectHelpMessage() {
        String expectedHelp = "Usage: set-calorie-goal <sex> <goal>";
        assertEquals(expectedHelp, setCalorieGoalCommand.getHelp());
    }
}

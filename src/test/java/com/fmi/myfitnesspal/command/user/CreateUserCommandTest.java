package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CreateUserCommandTest {

    @Mock
    private UserPool userPoolMock;

    private CreateUserCommand createUserCommand;

    @BeforeEach
    void setUp() {
        createUserCommand = new CreateUserCommand(userPoolMock);
    }

    @Test
    void testExecuteSuccessfullyCreatesUser() throws InvalidCommandException {
        List<String> validArguments = List.of(
                "Ivan_123", "180", "CENTIMETER", "80", "KILOGRAM", "25", "MALE", "BULGARIA", "ACTIVE", "2500"
        );

        String result = createUserCommand.execute(validArguments);

        assertEquals("Successfully created user: Ivan_123", result);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userPoolMock, times(1)).addUser(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        assertEquals("Ivan_123", createdUser.getUserName().userName());
        assertEquals(25, createdUser.getAge());
        assertEquals(2500, createdUser.getDailyCalorieGoal().get());
        assertEquals("MALE", createdUser.getSex().name());
    }

    @Test
    void testExecuteThrowsExceptionWhenInvalidArgumentCount() {
        List<String> invalidArguments = List.of("Ivan", "180");

        assertThrows(InvalidCommandException.class, () -> createUserCommand.execute(invalidArguments));

        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenUsernameFormatIsInvalid() {
        List<String> invalidArguments = List.of(
                "Ivan@BadName", "180", "CM", "80", "KG", "25", "MALE", "BULGARIA", "ACTIVE", "2500"
        );

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> createUserCommand.execute(invalidArguments));

        assertTrue(exception.getMessage().contains("Invalid username"));
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenEnumIsInvalid() {
        List<String> invalidArguments = List.of(
                "Ivan_123", "180", "CM", "80", "KG", "25", "ALIEN", "BULGARIA", "ACTIVE", "2500"
        );

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> createUserCommand.execute(invalidArguments));

        assertTrue(exception.getMessage().contains("Invalid argument format"));
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenNumbersAreNegative() {
        List<String> invalidArguments = List.of(
                "Ivan_123", "180", "CM", "-80", "KG", "25", "MALE", "BULGARIA", "ACTIVE", "2500"
        );

        assertThrows(InvalidCommandException.class, () -> createUserCommand.execute(invalidArguments));
        verifyNoInteractions(userPoolMock);
    }

    @Test
    void testNameReturnsCorrectValue() {
        assertEquals("create-user", createUserCommand.name());
    }

    @Test
    void testGetHelpReturnsCorrectValue() {
        String expectedHelp
                = "create-user <username> <height> <height_unit> "
                + "<weight> <weight_unit> <age> <sex> <country> <activityLevel> <dailyCalories>";

        assertEquals(expectedHelp, createUserCommand.getHelp());
    }
}

package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.goal.DailyCalorieGoal;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.fmi.myfitnesspal.constants.GlobalConstants.INVALID_USERNAME_FORMAT_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_USER_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_MATCHING_PASSWORD_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SwitchUserCommandTest {

    @Mock
    private UserPool userPoolMock;

    @Mock
    private CurrentSessionUser sessionUserMock;

    @Mock
    private UserSessionListener waterManagerMock;

    @Mock
    private UserSessionListener foodManagerMock;

    private SwitchUserCommand switchUserCommand;

    private final Height dummyHeight = new Height(175, LengthMeasurementUnit.CENTIMETER);
    private final Weight dummyWeight = new Weight(70, WeightMeasurementUnit.KILOGRAM);
    private final DailyCalorieGoal dummyCalorieGoal = new DailyCalorieGoal(20);
    private final UserPassword validPassword = UserPassword.fromRawPassword("StrongPass1!");

    @BeforeEach
    void setUp() {
        switchUserCommand
                = new SwitchUserCommand(userPoolMock, List.of(waterManagerMock, foodManagerMock), sessionUserMock);
    }

    @Test
    void testExecuteSuccessfullySwitchesUserAndNotifiesListeners() throws InvalidCommandException {
        UserName userName = new UserName("Ivan");
        User mockUser = User.builder(userName, validPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .setDailyCalorieGoal(Optional.of(dummyCalorieGoal))
                .build();

        when(userPoolMock.contains(userName)).thenReturn(true);
        when(userPoolMock.getUser(userName)).thenReturn(mockUser);

        String resultMessage = switchUserCommand.execute(List.of("Ivan", "StrongPass1!"));

        assertEquals("Successfully switched to user Ivan", resultMessage);
        verify(sessionUserMock, times(1)).setUser(mockUser);
        verify(waterManagerMock, times(1)).onUserSwitched(userName);
        verify(foodManagerMock, times(1)).onUserSwitched(userName);
    }

    @Test
    void testExecuteThrowsExceptionWhenPasswordIsIncorrect() {
        UserName userName = new UserName("Ivan");
        User mockUser = User.builder(userName, validPassword, dummyHeight, dummyWeight, 25, Sex.MALE).build();

        when(userPoolMock.contains(userName)).thenReturn(true);
        when(userPoolMock.getUser(userName)).thenReturn(mockUser);

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> switchUserCommand.execute(List.of("Ivan", "WrongPass2@")));

        assertEquals(NOT_MATCHING_PASSWORD_MESSAGE, exception.getMessage());
        verifyNoInteractions(sessionUserMock, waterManagerMock, foodManagerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenUserDoesNotExist() {
        UserName userName = new UserName("Ghost");

        when(userPoolMock.contains(userName)).thenReturn(false);

        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> switchUserCommand.execute(List.of("Ghost", "StrongPass1!")));
        assertEquals(NOT_EXISTING_USER_MESSAGE, exception.getMessage());
        verifyNoInteractions(sessionUserMock, waterManagerMock, foodManagerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenUsernameFormatIsInvalid() {
        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> switchUserCommand.execute(List.of("Ivan@123", "StrongPass1!")));
        assertEquals(INVALID_USERNAME_FORMAT_MESSAGE, exception.getMessage());
        verifyNoInteractions(userPoolMock, sessionUserMock, waterManagerMock, foodManagerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenNoArguments() {
        assertThrows(InvalidCommandException.class, () -> switchUserCommand.execute(List.of()),
                "Should throw InvalidCommandException when no arguments are provided");
        verifyNoInteractions(userPoolMock, sessionUserMock, waterManagerMock, foodManagerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenTooManyArguments() {
        assertThrows(InvalidCommandException.class, () -> switchUserCommand.execute(List.of("Ivan", "pass", "extra")),
                "Should throw InvalidCommandException when too many arguments are provided");
        verifyNoInteractions(userPoolMock, sessionUserMock, waterManagerMock, foodManagerMock);
    }

    @Test
    void testNameReturnsCorrectValue() {
        assertEquals("switch-user", switchUserCommand.name());
    }

    @Test
    void testGetHelpReturnsCorrectValue() {
        assertEquals("switch-user <userName>", switchUserCommand.getHelp());
    }
}

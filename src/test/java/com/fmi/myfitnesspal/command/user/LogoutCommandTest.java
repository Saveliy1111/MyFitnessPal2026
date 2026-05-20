package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.SUCCESSFULLY_LOGGED_OUT_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LogoutCommandTest {

    @Mock
    private CurrentSessionUser sessionUserMock;

    @Mock
    private UserSessionListener firstListenerMock;

    @Mock
    private UserSessionListener secondListenerMock;

    private LogoutCommand logoutCommand;

    @BeforeEach
    void setUp() {
        logoutCommand = new LogoutCommand(sessionUserMock, List.of(firstListenerMock, secondListenerMock));
    }

    @Test
    void testExecuteSuccessfullyLogsOutUserAndNotifiesListeners() throws InvalidCommandException {
        User dummyUser = mock(User.class);
        when(sessionUserMock.getUser()).thenReturn(dummyUser);

        String resultMessage = logoutCommand.execute(List.of());


        assertEquals(SUCCESSFULLY_LOGGED_OUT_MESSAGE, resultMessage);
        verify(sessionUserMock, times(1)).setUser(null);

        ArgumentCaptor<UserName> userNameCaptor = ArgumentCaptor.forClass(UserName.class);
        verify(firstListenerMock, times(1)).onUserSwitched(userNameCaptor.capture());
        assertEquals("Guest", userNameCaptor.getValue().userName());
        verify(secondListenerMock, times(1)).onUserSwitched(userNameCaptor.capture());
        assertEquals("Guest", userNameCaptor.getValue().userName());
    }

    @Test
    void testExecuteThrowsExceptionWhenAlreadyInGuestMode() {
        when(sessionUserMock.getUser()).thenReturn(null);


        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> logoutCommand.execute(List.of()));

        assertEquals("You are already in Guest mode.", exception.getMessage());
        verifyNoInteractions(firstListenerMock, secondListenerMock);
        verify(sessionUserMock, times(0)).setUser(null);
    }

    @Test
    void testExecuteThrowsExceptionWhenArgumentsAreProvided() {
        assertThrows(InvalidCommandException.class,
                () -> logoutCommand.execute(List.of("extra_argument")),
                "Should throw exception when arguments are provided to logout command.");

        verifyNoInteractions(sessionUserMock, firstListenerMock, secondListenerMock);
    }

    @Test
    void testNameReturnsCorrectValue() {
        assertEquals("logout", logoutCommand.name());
    }

    @Test
    void testGetHelpReturnsCorrectValue() {
        assertTrue(logoutCommand.getHelp().contains("Usage: logout"));
    }
}

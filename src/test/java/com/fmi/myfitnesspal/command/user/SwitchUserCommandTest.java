package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SwitchUserCommandTest {

    @Mock
    private UserSessionListener waterManagerMock;

    @Mock
    private UserSessionListener foodManagerMock;

    private SwitchUserCommand switchUserCommand;

    @BeforeEach
    void setUp() {
        switchUserCommand = new SwitchUserCommand(List.of(waterManagerMock, foodManagerMock));
    }

    @Test
    void testExecuteSuccessfullyNotifiesAllListeners() throws InvalidCommandException {
        String resultMessage = switchUserCommand.execute(List.of("Ivan"));

        assertEquals("Successfully switched to user Ivan", resultMessage);
        verify(waterManagerMock, times(1)).onUserSwitched("Ivan");
        verify(foodManagerMock, times(1)).onUserSwitched("Ivan");
    }

    @Test
    void testExecuteThrowsExceptionWhenNoArguments() {
        assertThrows(InvalidCommandException.class, () -> switchUserCommand.execute(List.of()),
                "Should throw InvalidCommandException when no arguments are provided");
        verifyNoInteractions(waterManagerMock, foodManagerMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenTooManyArguments() {
        assertThrows(InvalidCommandException.class, () -> switchUserCommand.execute(List.of("Ivan", "extra")),
                "Should throw InvalidCommandException when too many arguments are provided");
        verifyNoInteractions(waterManagerMock, foodManagerMock);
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

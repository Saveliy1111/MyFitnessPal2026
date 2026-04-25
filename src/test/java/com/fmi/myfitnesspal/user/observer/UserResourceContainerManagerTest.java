package com.fmi.myfitnesspal.user.observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class UserResourceContainerManagerTest {

    @Mock
    private Function<String, String> containerCreatorMock;

    private UserResourceContainerManager<String> containerManager;

    @BeforeEach
    public void setUp() {
        when(containerCreatorMock.apply(anyString())).thenAnswer(invocation -> {
            String username = invocation.getArgument(0);
            return "Diary for " + username;
        });
        containerManager = new UserResourceContainerManager<>("Guest", containerCreatorMock);
    }

    @Test
    void testInitialUserIsSetCorrectly() {
        assertEquals("Diary for Guest", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply("Guest");
    }

    @Test
    void testSwitchToNewUserCreatesNewResource() {
        containerManager.onUserSwitched("Ivan");

        assertEquals("Diary for Ivan", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply("Ivan");
    }

    @Test
    void testSwitchToExistingUserUsesCachedResource() {
        containerManager.onUserSwitched("Ivan");

        containerManager.onUserSwitched("Guest");

        assertEquals("Diary for Guest", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply("Guest");
        verify(containerCreatorMock, times(1)).apply("Ivan");
    }
}

package com.fmi.myfitnesspal.user.observer;

import com.fmi.myfitnesspal.user.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class UserResourceContainerManagerTest {

    @Mock
    private Function<UserName, String> containerCreatorMock;

    private UserResourceContainerManager<String> containerManager;

    private UserName guestUser;
    private UserName ivanUser;

    @BeforeEach
    public void setUp() {
        guestUser = new UserName("Guest");
        ivanUser = new UserName("Ivan");

        when(containerCreatorMock.apply(any(UserName.class))).thenAnswer(invocation -> {
            UserName usernameObj = invocation.getArgument(0);
            return "Diary for " + usernameObj.userName();
        });

        containerManager = new UserResourceContainerManager<>(guestUser, containerCreatorMock);
    }

    @Test
    void testInitialUserIsSetCorrectly() {
        assertEquals("Diary for Guest", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply(guestUser);
    }

    @Test
    void testSwitchToNewUserCreatesNewResource() {
        containerManager.onUserSwitched(ivanUser);

        assertEquals("Diary for Ivan", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply(ivanUser);
    }

    @Test
    void testSwitchToExistingUserUsesCachedResource() {
        containerManager.onUserSwitched(ivanUser);
        containerManager.onUserSwitched(guestUser);

        assertEquals("Diary for Guest", containerManager.getActiveResourceContainer());
        verify(containerCreatorMock, times(1)).apply(guestUser);
        verify(containerCreatorMock, times(1)).apply(ivanUser);
    }
}


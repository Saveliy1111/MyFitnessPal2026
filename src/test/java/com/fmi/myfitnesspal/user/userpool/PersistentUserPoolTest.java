package com.fmi.myfitnesspal.user.userpool;

import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistentUserPoolTest {

    @Mock
    private UserPool memoryUserPoolMock;

    @Mock
    private DataStorage<UserPool> createdUsersStorageMock;

    private Path testFilePath;
    private PersistentUserPool persistentUserPool;

    @BeforeEach
    void setUp() {
        testFilePath = Path.of("dummy_users.json");
        persistentUserPool = new PersistentUserPool(memoryUserPoolMock, createdUsersStorageMock, testFilePath);
    }

    @Test
    void constructorShouldTriggerLoad() throws IOException {
        verify(createdUsersStorageMock, times(1)).load(memoryUserPoolMock, testFilePath);
    }

    @Test
    void constructorWithIOExceptionShouldNotThrow() throws IOException {
        doThrow(new IOException("Simulated load error"))
                .when(createdUsersStorageMock).load(memoryUserPoolMock, testFilePath);

        assertDoesNotThrow(() -> new PersistentUserPool(memoryUserPoolMock, createdUsersStorageMock, testFilePath));
    }

    @Test
    void addUserShouldTriggerSave() throws IOException {
        User userMock = mock(User.class);

        persistentUserPool.addUser(userMock);

        verify(memoryUserPoolMock, times(1)).addUser(userMock);
        verify(createdUsersStorageMock, times(1)).save(memoryUserPoolMock, testFilePath);
    }

    @Test
    void addUserWithIOExceptionShouldNotThrow() throws IOException {
        User userMock = mock(User.class);

        doThrow(new IOException("Simulated disk error"))
                .when(createdUsersStorageMock).save(memoryUserPoolMock, testFilePath);

        assertDoesNotThrow(() -> persistentUserPool.addUser(userMock));
        verify(memoryUserPoolMock, times(1)).addUser(userMock);
    }

    @Test
    void removeUserShouldTriggerSave() throws IOException {
        UserName userNameMock = mock(UserName.class);

        persistentUserPool.removeUser(userNameMock);

        verify(memoryUserPoolMock, times(1)).removeUser(userNameMock);
        verify(createdUsersStorageMock, times(1)).save(memoryUserPoolMock, testFilePath);
    }

    @Test
    void updateUserShouldTriggerSave() throws IOException {
        User userMock = mock(User.class);

        persistentUserPool.updateUser(userMock);

        verify(memoryUserPoolMock, times(1)).updateUser(userMock);
        verify(createdUsersStorageMock, times(1)).save(memoryUserPoolMock, testFilePath);
    }

    @Test
    void getUserShouldNotTriggerSave() throws IOException {
        UserName userNameMock = mock(UserName.class);
        User expectedUser = mock(User.class);

        when(memoryUserPoolMock.getUser(userNameMock)).thenReturn(expectedUser);

        User actualUser = persistentUserPool.getUser(userNameMock);

        assertEquals(expectedUser, actualUser);
        verify(memoryUserPoolMock, times(1)).getUser(userNameMock);
        verify(createdUsersStorageMock, times(0)).save(memoryUserPoolMock, testFilePath);
    }

    @Test
    void getAllUsersShouldNotTriggerSave() throws IOException {
        Collection<User> expectedUsers = List.of(mock(User.class), mock(User.class));
        when(memoryUserPoolMock.getAllUsers()).thenReturn(expectedUsers);

        Collection<User> actualUsers = persistentUserPool.getAllUsers();

        assertEquals(expectedUsers, actualUsers);
        verify(memoryUserPoolMock, times(1)).getAllUsers();
        verify(createdUsersStorageMock, times(0)).save(memoryUserPoolMock, testFilePath);
    }

    @Test
    void containsShouldNotTriggerSave() throws IOException {
        UserName userNameMock = mock(UserName.class);
        when(memoryUserPoolMock.contains(userNameMock)).thenReturn(true);

        boolean result = persistentUserPool.contains(userNameMock);

        assertTrue(result);
        verify(memoryUserPoolMock, times(1)).contains(userNameMock);
        verify(createdUsersStorageMock, times(0)).save(memoryUserPoolMock, testFilePath);
    }
}

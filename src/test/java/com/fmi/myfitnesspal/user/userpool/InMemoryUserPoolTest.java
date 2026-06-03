package com.fmi.myfitnesspal.user.userpool;

import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.goal.DailyCalorieGoal;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Optional;

import static com.fmi.myfitnesspal.constants.GlobalConstants.ALREADY_ADDED_USER_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NOT_EXISTING_USER_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryUserPoolTest {

    private InMemoryUserPool userPool;
    private User testUser;
    private UserName testUserName;

    private final Height dummyHeight = new Height(175, LengthMeasurementUnit.CENTIMETER);
    private final Weight dummyWeight = new Weight(70, WeightMeasurementUnit.KILOGRAM);
    private final DailyCalorieGoal dummyCalorieGoal = new DailyCalorieGoal(2000);
    private final UserPassword dummyPassword = UserPassword.fromRawPassword("StrongPass1!");

    @BeforeEach
    void setUp() {
        userPool = new InMemoryUserPool();
        testUserName = new UserName("Ivan");

        testUser = User.builder(testUserName, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .setDailyCalorieGoal(Optional.of(dummyCalorieGoal))
                .build();
    }

    @Test
    void testAddUserSuccessfullyAddsUser() {
        userPool.addUser(testUser);

        assertTrue(userPool.contains(testUserName));
        assertEquals(testUser, userPool.getUser(testUserName));
        Collection<User> allUsers = userPool.getAllUsers();
        assertEquals(1, allUsers.size());
        assertTrue(allUsers.contains(testUser));
    }

    @Test
    void testAddUserThrowsExceptionWhenUserAlreadyExists() {
        userPool.addUser(testUser);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userPool.addUser(testUser));
        assertEquals(ALREADY_ADDED_USER_MESSAGE, exception.getMessage());
    }

    @Test
    void testRemoveUserSuccessfullyRemovesUser() {
        userPool.addUser(testUser);
        assertTrue(userPool.contains(testUserName));

        userPool.removeUser(testUserName);

        assertFalse(userPool.contains(testUserName));
        assertEquals(0, userPool.getAllUsers().size());
    }

    @Test
    void testRemoveUserThrowsExceptionWhenUserDoesNotExist() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userPool.removeUser(testUserName));

        assertEquals(NOT_EXISTING_USER_MESSAGE, exception.getMessage());
    }

    @Test
    void testContainsReturnsFalseForNull() {
        assertFalse(userPool.contains(null));
    }

    @Test
    void testContainsReturnsFalseForNonExistentUser() {
        UserName nonExistentName = new UserName("Maria");
        assertFalse(userPool.contains(nonExistentName));
    }

    @Test
    void testGetUserThrowsExceptionWhenUserDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> userPool.getUser(testUserName));
    }

    @Test
    void testUpdateUserSuccessfullyUpdatesExistingUser() {
        DailyCalorieGoal newCalorieGoal = new DailyCalorieGoal(2500);
        userPool.addUser(testUser);
        User updatedUser = User.builder(testUserName, dummyPassword, dummyHeight, dummyWeight, 25, Sex.MALE)
                .setDailyCalorieGoal(Optional.of(newCalorieGoal))
                .build();

        userPool.updateUser(updatedUser);

        User fetchedUser = userPool.getUser(testUserName);

        assertEquals(2500, fetchedUser.getDailyCalorieGoalValue());
    }

    @Test
    void testUpdateUserThrowsExceptionWhenUserDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> userPool.updateUser(testUser));
    }
}

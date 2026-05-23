package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.storage.sync.FileSyncManager;
import com.fmi.myfitnesspal.storage.sync.SyncContext;
import com.fmi.myfitnesspal.user.UserSessionManager;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;

import static com.fmi.myfitnesspal.constants.GlobalConstants.BASE_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_DIARY_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MEAL_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.RECIPE_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USERS_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WATER_DIARY_FILE_NAME;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileSyncManagerTest {

    @Mock
    private UserSessionManager currentUserMock;

    @Mock private FoodDiary foodDiaryMock;
    @Mock private FoodPool foodPoolMock;
    @Mock private MealPool mealPoolMock;
    @Mock private RecipePool recipePoolMock;
    @Mock private WaterDiary waterDiaryMock;

    @Mock private DataStorage<FoodDiary> foodDiaryStorageMock;
    @Mock private DataStorage<FoodPool> foodPoolStorageMock;
    @Mock private DataStorage<MealPool> mealPoolStorageMock;
    @Mock private DataStorage<RecipePool> recipePoolStorageMock;
    @Mock private DataStorage<WaterDiary> waterDiaryStorageMock;

    @Mock private Runnable foodDiaryCleanerMock;
    @Mock private Runnable foodPoolCleanerMock;
    @Mock private Runnable mealPoolCleanerMock;
    @Mock private Runnable recipePoolCleanerMock;
    @Mock private Runnable waterDiaryCleanerMock;

    private FileSyncManager fileSyncManager;

    private User userMock;
    private final String testUsername = "Ivan";

    @BeforeEach
    void setUp() {
        userMock = mock(User.class);
        UserName userNameMock = new UserName(testUsername);

       lenient().when(userMock.getUserName()).thenReturn(userNameMock);

        fileSyncManager = new FileSyncManager(
                currentUserMock,
                new SyncContext<>(foodDiaryMock, foodDiaryStorageMock, foodDiaryCleanerMock),
                new SyncContext<>(foodPoolMock, foodPoolStorageMock, foodPoolCleanerMock),
                new SyncContext<>(mealPoolMock, mealPoolStorageMock, mealPoolCleanerMock),
                new SyncContext<>(recipePoolMock, recipePoolStorageMock, recipePoolCleanerMock),
                new SyncContext<>(waterDiaryMock, waterDiaryStorageMock, waterDiaryCleanerMock)
        );
    }

    @Test
    void testExportDataSavesToCorrectPathsForLoggedUser() throws IOException {
        when(currentUserMock.getCurrentUser()).thenReturn(userMock);

        fileSyncManager.exportData();

        verify(foodDiaryStorageMock, times(1))
                .save(foodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_DIARY_FILE_NAME));
        verify(foodPoolStorageMock, times(1))
                .save(foodPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_POOL_FILE_NAME));
        verify(mealPoolStorageMock, times(1))
                .save(mealPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, MEAL_POOL_FILE_NAME));
        verify(recipePoolStorageMock, times(1))
                .save(recipePoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, RECIPE_POOL_FILE_NAME));
        verify(waterDiaryStorageMock, times(1))
                .save(waterDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, WATER_DIARY_FILE_NAME));
    }

    @Test
    void testExportDataSavesToGuestFolderWhenNoUserIsLogged() throws IOException {
        when(currentUserMock.getCurrentUser()).thenReturn(null);

        fileSyncManager.exportData();

        verify(foodDiaryStorageMock, times(1))
                .save(foodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, "Guest", FOOD_DIARY_FILE_NAME));
    }

    @Test
    void testImportDataClearsMemoryBeforeLoadingData() throws IOException {
        when(currentUserMock.getCurrentUser()).thenReturn(userMock);

        fileSyncManager.importData();

        verify(foodDiaryCleanerMock, times(1)).run();
        verify(foodPoolCleanerMock, times(1)).run();
        verify(mealPoolCleanerMock, times(1)).run();
        verify(recipePoolCleanerMock, times(1)).run();
        verify(waterDiaryCleanerMock, times(1)).run();

        verify(foodDiaryStorageMock, times(1))
                .load(foodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_DIARY_FILE_NAME));
        verify(foodPoolStorageMock, times(1))
                .load(foodPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_POOL_FILE_NAME));
        verify(mealPoolStorageMock, times(1))
                .load(mealPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, MEAL_POOL_FILE_NAME));
        verify(recipePoolStorageMock, times(1))
                .load(recipePoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, RECIPE_POOL_FILE_NAME));
        verify(waterDiaryStorageMock, times(1))
                .load(waterDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, WATER_DIARY_FILE_NAME));
    }

    @Test
    void testImportDataLoadsFromGuestFolderWhenNoUserIsLogged() throws IOException {
        when(currentUserMock.getCurrentUser()).thenReturn(null);

        fileSyncManager.importData();

        verify(foodDiaryCleanerMock, times(1)).run();
        verify(foodDiaryStorageMock, times(1))
                .load(foodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, "Guest", FOOD_DIARY_FILE_NAME));
    }
}

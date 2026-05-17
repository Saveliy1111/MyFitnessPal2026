package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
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
class DataSyncManagerTest {

    @Mock
    private CurrentSessionUser currentUserMock;

    @Mock private FoodDiary memoryFoodDiaryMock;
    @Mock private FoodPool memoryFoodPoolMock;
    @Mock private MealPool memoryMealPoolMock;
    @Mock private RecipePool memoryRecipePoolMock;
    @Mock private WaterDiary memoryWaterDiaryMock;

    @Mock private DataStorage<FoodDiary> foodDiaryStorageMock;
    @Mock private DataStorage<FoodPool> foodPoolStorageMock;
    @Mock private DataStorage<MealPool> mealPoolStorageMock;
    @Mock private DataStorage<RecipePool> recipePoolStorageMock;
    @Mock private DataStorage<WaterDiary> waterDiaryStorageMock;

    private DataSyncManager dataSyncManager;

    private User userMock;
    private final String testUsername = "Ivan";

    @BeforeEach
    void setUp() {
        userMock = mock(User.class);
        UserName userNameMock = new UserName(testUsername);

       lenient().when(userMock.getUserName()).thenReturn(userNameMock);

        dataSyncManager = new DataSyncManager(
                currentUserMock,
                memoryFoodDiaryMock, foodDiaryStorageMock,
                memoryFoodPoolMock, foodPoolStorageMock,
                memoryMealPoolMock, mealPoolStorageMock,
                memoryRecipePoolMock, recipePoolStorageMock,
                memoryWaterDiaryMock, waterDiaryStorageMock
        );
    }

    @Test
    void testExportDataSavesToCorrectPathsForLoggedUser() throws IOException {
        when(currentUserMock.getUser()).thenReturn(userMock);

        dataSyncManager.exportData();

        verify(foodDiaryStorageMock, times(1))
                .save(memoryFoodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_DIARY_FILE_NAME));
        verify(foodPoolStorageMock, times(1))
                .save(memoryFoodPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_POOL_FILE_NAME));
        verify(mealPoolStorageMock, times(1))
                .save(memoryMealPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, MEAL_POOL_FILE_NAME));
        verify(recipePoolStorageMock, times(1))
                .save(memoryRecipePoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, RECIPE_POOL_FILE_NAME));
        verify(waterDiaryStorageMock, times(1))
                .save(memoryWaterDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, WATER_DIARY_FILE_NAME));
    }

    @Test
    void testExportDataSavesToGuestFolderWhenNoUserIsLogged() throws IOException {
        when(currentUserMock.getUser()).thenReturn(null);

        dataSyncManager.exportData();

        verify(foodDiaryStorageMock, times(1))
                .save(memoryFoodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, "Guest", FOOD_DIARY_FILE_NAME));
    }

    @Test
    void testImportDataClearsMemoryBeforeLoadingData() throws IOException {
        when(currentUserMock.getUser()).thenReturn(userMock);

        dataSyncManager.importData();

        verify(memoryFoodDiaryMock, times(1)).clear();
        verify(memoryFoodPoolMock, times(1)).clear();
        verify(memoryMealPoolMock, times(1)).clear();
        verify(memoryRecipePoolMock, times(1)).clear();
        verify(memoryWaterDiaryMock, times(1)).clear();

        verify(foodDiaryStorageMock, times(1))
                .load(memoryFoodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_DIARY_FILE_NAME));
        verify(foodPoolStorageMock, times(1))
                .load(memoryFoodPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, FOOD_POOL_FILE_NAME));
        verify(mealPoolStorageMock, times(1))
                .load(memoryMealPoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, MEAL_POOL_FILE_NAME));
        verify(recipePoolStorageMock, times(1))
                .load(memoryRecipePoolMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, RECIPE_POOL_FILE_NAME));
        verify(waterDiaryStorageMock, times(1))
                .load(memoryWaterDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, testUsername, WATER_DIARY_FILE_NAME));
    }

    @Test
    void testImportDataLoadsFromGuestFolderWhenNoUserIsLogged() throws IOException {
        when(currentUserMock.getUser()).thenReturn(null);

        dataSyncManager.importData();

        verify(memoryFoodDiaryMock, times(1)).clear();
        verify(foodDiaryStorageMock, times(1))
                .load(memoryFoodDiaryMock,
                        Path.of(BASE_DIRECTORY, USERS_DIRECTORY, "Guest", FOOD_DIARY_FILE_NAME));
    }
}

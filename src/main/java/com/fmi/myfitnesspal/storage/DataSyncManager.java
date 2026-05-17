package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;

import java.io.IOException;
import java.nio.file.Path;

import static com.fmi.myfitnesspal.constants.GlobalConstants.BASE_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_DIARY_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MEAL_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.RECIPE_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USERS_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WATER_DIARY_FILE_NAME;

public final class DataSyncManager {
    private final CurrentSessionUser currentUser;

    private final FoodDiary memoryFoodDiary;
    private final FoodPool memoryFoodPool;
    private final MealPool memoryMealPool;
    private final RecipePool memoryRecipePool;
    private final WaterDiary memoryWaterDiary;

    private final DataStorage<FoodDiary> foodDiaryStorage;
    private final DataStorage<FoodPool> foodPoolStorage;
    private final DataStorage<MealPool> mealPoolStorage;
    private final DataStorage<RecipePool> recipePoolStorage;
    private final DataStorage<WaterDiary> waterDiaryStorage;

    public DataSyncManager(CurrentSessionUser currentUser,
                           FoodDiary memoryFoodDiary, DataStorage<FoodDiary> foodDiaryStorage,
                           FoodPool memoryFoodPool, DataStorage<FoodPool> foodPoolStorage,
                           MealPool memoryMealPool, DataStorage<MealPool> mealPoolStorage,
                           RecipePool memoryRecipePool, DataStorage<RecipePool> recipePoolStorage,
                           WaterDiary memoryWaterDiary, DataStorage<WaterDiary> waterDiaryStorage) {

        this.currentUser = currentUser;
        this.memoryFoodDiary = memoryFoodDiary;
        this.foodDiaryStorage = foodDiaryStorage;
        this.memoryFoodPool = memoryFoodPool;
        this.foodPoolStorage = foodPoolStorage;
        this.memoryMealPool = memoryMealPool;
        this.mealPoolStorage = mealPoolStorage;
        this.memoryRecipePool = memoryRecipePool;
        this.recipePoolStorage = recipePoolStorage;
        this.memoryWaterDiary = memoryWaterDiary;
        this.waterDiaryStorage = waterDiaryStorage;
    }

    public void exportData() throws IOException {
        String username = getActiveUsername();

        foodDiaryStorage.save(memoryFoodDiary, resolvePath(username, FOOD_DIARY_FILE_NAME));
        foodPoolStorage.save(memoryFoodPool, resolvePath(username, FOOD_POOL_FILE_NAME));
        mealPoolStorage.save(memoryMealPool, resolvePath(username, MEAL_POOL_FILE_NAME));
        recipePoolStorage.save(memoryRecipePool, resolvePath(username, RECIPE_POOL_FILE_NAME));
        waterDiaryStorage.save(memoryWaterDiary, resolvePath(username, WATER_DIARY_FILE_NAME));
    }

    public void importData() throws IOException {
        String username = getActiveUsername();

        memoryFoodDiary.clear();
        memoryFoodPool.clear();
        memoryMealPool.clear();
        memoryRecipePool.clear();
        memoryWaterDiary.clear();

        foodDiaryStorage.load(memoryFoodDiary, resolvePath(username, FOOD_DIARY_FILE_NAME));
        foodPoolStorage.load(memoryFoodPool, resolvePath(username, FOOD_POOL_FILE_NAME));
        mealPoolStorage.load(memoryMealPool, resolvePath(username, MEAL_POOL_FILE_NAME));
        recipePoolStorage.load(memoryRecipePool, resolvePath(username, RECIPE_POOL_FILE_NAME));
        waterDiaryStorage.load(memoryWaterDiary, resolvePath(username, WATER_DIARY_FILE_NAME));
    }

    private String getActiveUsername() {
        User activeUser = this.currentUser.getUser();

        if (activeUser == null) {
            return "Guest";
        }

        return activeUser.getUserName().userName();
    }

    private Path resolvePath(String username, String fileName) {
        return Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, fileName);
    }
}

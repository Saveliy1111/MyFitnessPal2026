package com.fmi.myfitnesspal.storage.sync;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.user.UserSessionManager;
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
import static com.fmi.myfitnesspal.utility.validator.Validator.requireNotNull;

public final class FileSyncManager implements DataSyncManager {
    private final UserSessionManager currentUser;

    private final SyncContext<FoodDiary> foodDiaryContext;
    private final SyncContext<FoodPool> foodPoolContext;
    private final SyncContext<MealPool> mealPoolContext;
    private final SyncContext<RecipePool> recipePoolContext;
    private final SyncContext<WaterDiary> waterDiaryContext;

    public FileSyncManager(UserSessionManager currentUser,
                           SyncContext<FoodDiary> foodDiaryContext,
                           SyncContext<FoodPool> foodPoolContext,
                           SyncContext<MealPool> mealPoolContext,
                           SyncContext<RecipePool> recipePoolContext,
                           SyncContext<WaterDiary> waterDiaryContext) {

        requireNotNull(currentUser, "Current session user cannot be null");
        requireNotNull(foodDiaryContext, "Food diary context cannot be null");
        requireNotNull(foodPoolContext, "Food pool context cannot be null");
        requireNotNull(mealPoolContext, "Meal pool context cannot be null");
        requireNotNull(recipePoolContext, "Recipe pool context cannot be null");
        requireNotNull(waterDiaryContext, "Water diary context cannot be null");

        this.currentUser = currentUser;
        this.foodDiaryContext = foodDiaryContext;
        this.foodPoolContext = foodPoolContext;
        this.mealPoolContext = mealPoolContext;
        this.recipePoolContext = recipePoolContext;
        this.waterDiaryContext = waterDiaryContext;
    }

    @Override
    public void exportData() throws IOException {
        String username = getActiveUsername();

        foodDiaryContext.storage().save(foodDiaryContext.resource(), resolvePath(username, FOOD_DIARY_FILE_NAME));
        foodPoolContext.storage().save(foodPoolContext.resource(), resolvePath(username, FOOD_POOL_FILE_NAME));
        mealPoolContext.storage().save(mealPoolContext.resource(), resolvePath(username, MEAL_POOL_FILE_NAME));
        recipePoolContext.storage().save(recipePoolContext.resource(), resolvePath(username, RECIPE_POOL_FILE_NAME));
        waterDiaryContext.storage().save(waterDiaryContext.resource(), resolvePath(username, WATER_DIARY_FILE_NAME));
    }

    @Override
    public void importData() throws IOException {
        String username = getActiveUsername();

        foodDiaryContext.clearResource();
        foodPoolContext.clearResource();
        mealPoolContext.clearResource();
        recipePoolContext.clearResource();
        waterDiaryContext.clearResource();

        foodDiaryContext.storage().load(foodDiaryContext.resource(), resolvePath(username, FOOD_DIARY_FILE_NAME));
        foodPoolContext.storage().load(foodPoolContext.resource(), resolvePath(username, FOOD_POOL_FILE_NAME));
        mealPoolContext.storage().load(mealPoolContext.resource(), resolvePath(username, MEAL_POOL_FILE_NAME));
        recipePoolContext.storage().load(recipePoolContext.resource(), resolvePath(username, RECIPE_POOL_FILE_NAME));
        waterDiaryContext.storage().load(waterDiaryContext.resource(), resolvePath(username, WATER_DIARY_FILE_NAME));
    }

    private String getActiveUsername() {
        User activeUser = this.currentUser.getCurrentUser();

        if (activeUser == null) {
            return "Guest";
        }

        return activeUser.getUserName().userName();
    }

    private Path resolvePath(String username, String fileName) {
        return Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, fileName);
    }
}

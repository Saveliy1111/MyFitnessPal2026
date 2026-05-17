package com.fmi.myfitnesspal.cli;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.PersistentFoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.InMemoryFoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.PersistentFoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.InMemoryMealPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.mealpool.PersistentMealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.InMemoryRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.PersistentRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.storage.DataSyncManager;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.userpool.InMemoryUserPool;
import com.fmi.myfitnesspal.user.userpool.PersistentUserPool;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.water.waterdiary.InMemoryWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.PersistentWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.storage.JacksonFileStorage;
import org.external.storage.dataholder.nutrition.FoodDiaryJsonFormat;
import org.external.storage.dataholder.nutrition.FoodPoolJsonFormat;
import org.external.storage.dataholder.nutrition.MealPoolJsonFormat;
import org.external.storage.dataholder.nutrition.RecipePoolJsonFormat;
import org.external.storage.dataholder.user.UserPoolJsonFormat;
import org.external.storage.dataholder.water.WaterDiaryJsonFormat;
import org.external.storage.strategy.FoodDiaryMappingStrategy;
import org.external.storage.strategy.FoodPoolMappingStrategy;
import org.external.storage.strategy.MealPoolMappingStrategy;
import org.external.storage.strategy.RecipePoolMappingStrategy;
import org.external.storage.strategy.UserPoolMappingStrategy;
import org.external.storage.strategy.WaterDiaryMappingStrategy;

import java.nio.file.Path;
import java.util.Optional;

import static com.fmi.myfitnesspal.constants.GlobalConstants.BASE_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_DIARY_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MEAL_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.RECIPE_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USERS_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USER_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WATER_DIARY_FILE_NAME;

public final class AppResourceFactory {

    private final boolean persistent;

    public AppResourceFactory(boolean persistent) {
        this.persistent = persistent;
    }

    public UserPool createUserPool() {
        InMemoryUserPool memoryPool = new InMemoryUserPool();
        DataStorage<UserPool> storage = new JacksonFileStorage<>(
                UserPoolJsonFormat.class, new UserPoolMappingStrategy());
        Path path = Path.of(BASE_DIRECTORY, USER_POOL_FILE_NAME);

        if (this.persistent) {
            return new PersistentUserPool(memoryPool, storage, path);
        } else {
            try {
                storage.load(memoryPool, path);
            } catch (Exception e) {
                System.out.println("User pool not loaded!");
            }
            return memoryPool;
        }
    }

    public WaterDiary createWaterDiary(UserName username) {
        if (persistent) {
            return new PersistentWaterDiary(
                    new InMemoryWaterDiary(),
                    new JacksonFileStorage<>(WaterDiaryJsonFormat.class, new WaterDiaryMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username.userName(), WATER_DIARY_FILE_NAME)
            );
        }
        return new InMemoryWaterDiary();
    }

    public FoodDiary createFoodDiary(UserName username) {
        if (persistent) {
            return new PersistentFoodDiary(
                    new InMemoryFoodDiary(),
                    new JacksonFileStorage<>(FoodDiaryJsonFormat.class, new FoodDiaryMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username.userName(), FOOD_DIARY_FILE_NAME)
            );
        }
        return new InMemoryFoodDiary();
    }

    public FoodPool createFoodPool(UserName username) {
        if (persistent) {
            return new PersistentFoodPool(
                    new InMemoryFoodPool(),
                    new JacksonFileStorage<>(FoodPoolJsonFormat.class, new FoodPoolMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username.userName(), FOOD_POOL_FILE_NAME)
            );
        }
        return new InMemoryFoodPool();
    }

    public MealPool createMealPool(UserName username) {
        if (persistent) {
            return new PersistentMealPool(
                    new InMemoryMealPool(),
                    new JacksonFileStorage<>(MealPoolJsonFormat.class, new MealPoolMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username.userName(), MEAL_POOL_FILE_NAME)
            );
        }
        return new InMemoryMealPool();
    }

    public RecipePool createRecipePool(UserName username) {
        if (persistent) {
            return new PersistentRecipePool(
                    new InMemoryRecipePool(),
                    new JacksonFileStorage<>(RecipePoolJsonFormat.class, new RecipePoolMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username.userName(), RECIPE_POOL_FILE_NAME)
            );
        }
        return new InMemoryRecipePool();
    }

    public Optional<DataSyncManager> createDataSyncManager(CurrentSessionUser currentSessionUser,
                                                           FoodDiary foodDiary, FoodPool foodPool,
                                                           MealPool mealPool, RecipePool recipePool,
                                                           WaterDiary waterDiary) {

        if (this.persistent) {
            return Optional.empty();
        }

        DataStorage<FoodDiary> foodDiaryStorage = new JacksonFileStorage<>(
                FoodDiaryJsonFormat.class, new FoodDiaryMappingStrategy());

        DataStorage<FoodPool> foodPoolStorage = new JacksonFileStorage<>(
                FoodPoolJsonFormat.class, new FoodPoolMappingStrategy());

        DataStorage<MealPool> mealPoolStorage = new JacksonFileStorage<>(
                MealPoolJsonFormat.class, new MealPoolMappingStrategy());

        DataStorage<RecipePool> recipePoolStorage = new JacksonFileStorage<>(
                RecipePoolJsonFormat.class, new RecipePoolMappingStrategy());

        DataStorage<WaterDiary> waterDiaryStorage = new JacksonFileStorage<>(
                WaterDiaryJsonFormat.class, new WaterDiaryMappingStrategy());

        DataSyncManager manager = new DataSyncManager(
                currentSessionUser,
                foodDiary, foodDiaryStorage,
                foodPool, foodPoolStorage,
                mealPool, mealPoolStorage,
                recipePool, recipePoolStorage,
                waterDiary, waterDiaryStorage
        );

        return Optional.of(manager);
    }
}

package com.fmi.myfitnesspal.cli;

import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.PersistentFoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.InMemoryFoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.PersistentFoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.InMemoryMealPool;
import com.fmi.myfitnesspal.nutrition.mealpool.PersistentMealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.InMemoryRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.PersistentRecipePool;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.userpool.InMemoryUserPool;
import com.fmi.myfitnesspal.user.userpool.PersistentUserPool;
import com.fmi.myfitnesspal.water.waterdiary.InMemoryWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.PersistentWaterDiary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public final class AppResourceFactoryTest {

    private UserName testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserName("TestUser");
    }

    @Test
    void testCreateInMemoryResources() {
        AppResourceFactory factory = new AppResourceFactory(false);

        assertTrue(factory.createUserPool() instanceof InMemoryUserPool);
        assertTrue(factory.createWaterDiary(testUser) instanceof InMemoryWaterDiary);
        assertTrue(factory.createFoodDiary(testUser) instanceof InMemoryFoodDiary);
        assertTrue(factory.createFoodPool(testUser) instanceof InMemoryFoodPool);
        assertTrue(factory.createMealPool(testUser) instanceof InMemoryMealPool);
        assertTrue(factory.createRecipePool(testUser) instanceof InMemoryRecipePool);
    }

    @Test
    void testCreatePersistentResources() {
        AppResourceFactory factory = new AppResourceFactory(true);

        assertTrue(factory.createUserPool() instanceof PersistentUserPool);
        assertTrue(factory.createWaterDiary(testUser) instanceof PersistentWaterDiary);
        assertTrue(factory.createFoodDiary(testUser) instanceof PersistentFoodDiary);
        assertTrue(factory.createFoodPool(testUser) instanceof PersistentFoodPool);
        assertTrue(factory.createMealPool(testUser) instanceof PersistentMealPool);
        assertTrue(factory.createRecipePool(testUser) instanceof PersistentRecipePool);
    }
}

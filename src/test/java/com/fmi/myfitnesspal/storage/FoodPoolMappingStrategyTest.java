package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.InMemoryFoodPool;
import org.external.storage.dataholder.nutrition.FoodJsonFormat;
import org.external.storage.dataholder.nutrition.FoodPoolJsonFormat;
import org.external.storage.strategy.FoodPoolMappingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class FoodPoolMappingStrategyTest {

    private FoodPoolMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new FoodPoolMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        FoodPool foodPool = new InMemoryFoodPool();
        Food apple = Food.builder(new FoodId("Fruit", "Apple"), 100.0, 52.0)
                .setCarbs(Optional.of(14.0))
                .build();
        foodPool.addFood(apple);

        FoodPoolJsonFormat resultJsonData = strategy.extractJsonData(foodPool);

        assertEquals(1, resultJsonData.foods().size());

        FoodJsonFormat mappedApple = resultJsonData.foods().get(0);
        assertEquals("Fruit", mappedApple.brand());
        assertEquals("Apple", mappedApple.description());
        assertEquals(100.0, mappedApple.servingSize());
        assertEquals(52.0, mappedApple.calories());

        assertEquals(14.0, mappedApple.carbs());
        assertNull(mappedApple.fats(), "fats not added to the food should be null");
        assertNull(mappedApple.protein(), "protein not added to the food should be null");
    }

    @Test
    void testFillDomain() {
        FoodPool emptyPool = new InMemoryFoodPool();
        FoodJsonFormat jsonChicken = new FoodJsonFormat(
                "Meat", "Chicken", 150.0, 165.0, null, 3.6, 31.0
        );
        FoodPoolJsonFormat foodPoolJsonData = new FoodPoolJsonFormat(List.of(jsonChicken));

        strategy.fillDomain(emptyPool, foodPoolJsonData);

        List<Food> loadedFoods = new ArrayList<>(emptyPool.getAllFoods());
        assertEquals(1, loadedFoods.size());

        Food loadedChicken = loadedFoods.get(0);
        assertEquals("Meat", loadedChicken.getId().brand());
        assertEquals("Chicken", loadedChicken.getId().description());
        assertEquals(150.0, loadedChicken.getServingSize());
        assertEquals(165.0, loadedChicken.getCalories());

        assertTrue(loadedChicken.getCarbs().isEmpty(), "Should be empty Optional");
        assertEquals(3.6, loadedChicken.getFats().get());
        assertEquals(31.0, loadedChicken.getProtein().get());
    }
}

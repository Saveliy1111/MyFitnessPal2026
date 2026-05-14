package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.mealpool.InMemoryMealPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import org.external.storage.dataholder.nutrition.FoodJsonFormat;
import org.external.storage.dataholder.nutrition.MealJsonFormat;
import org.external.storage.dataholder.nutrition.MealPoolJsonFormat;
import org.external.storage.strategy.MealPoolMappingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class MealPoolMappingStrategyTest {

    private MealPoolMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new MealPoolMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        MealPool mealPool = new InMemoryMealPool();
        Meal bolognese = new Meal(new MealId("Pasta", "Bolognese"));
        Food pasta = Food.builder(new FoodId("Carbs", "Spaghetti"), 100, 350).build();
        bolognese.addFood(pasta, 1.0);
        mealPool.addMeal(bolognese);

        MealPoolJsonFormat resultJsonData = strategy.extractJsonData(mealPool);

        assertEquals(1, resultJsonData.meals().size());

        MealJsonFormat mappedMeal = resultJsonData.meals().get(0);
        assertEquals("Pasta", mappedMeal.name());
        assertEquals("Bolognese", mappedMeal.description());
        assertEquals(1, mappedMeal.foods().size());
    }

    @Test
    void testFillDomain() {
        MealPool emptyPool = new InMemoryMealPool();
        FoodJsonFormat jsonPasta = new FoodJsonFormat("Carbs", "Spaghetti", 100.0, 350.0, 70.0, 1.5, 12.0);
        MealJsonFormat jsonMeal = new MealJsonFormat("Pasta", "Bolognese", List.of(jsonPasta));
        MealPoolJsonFormat mealPoolJsonData
                = new MealPoolJsonFormat(List.of(jsonMeal));

        strategy.fillDomain(emptyPool, mealPoolJsonData);

        List<Meal> loadedMeals = new ArrayList<>(emptyPool.getAllMeals());
        assertEquals(1, loadedMeals.size());

        Meal loadedMeal = loadedMeals.get(0);
        assertEquals("Pasta", loadedMeal.getId().name());
        assertEquals("Bolognese", loadedMeal.getId().description());
        assertEquals(350.0, loadedMeal.getCalories());
    }
}

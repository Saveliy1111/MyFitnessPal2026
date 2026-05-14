package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import org.external.storage.dataholder.nutrition.ConsumedFoodJsonFormat;
import org.external.storage.dataholder.nutrition.FoodDiaryJsonFormat;
import org.external.storage.dataholder.nutrition.FoodJsonFormat;
import org.external.storage.dataholder.nutrition.ConsumedRecipeJsonFormat;
import org.external.storage.dataholder.nutrition.RecipeJsonFormat;
import org.external.storage.strategy.FoodDiaryMappingStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class FoodDiaryMappingStrategyTest {

    private FoodDiaryMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new FoodDiaryMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        FoodDiary diary = new InMemoryFoodDiary();
        Food apple = Food.builder(new FoodId("Fruit", "Apple"), 100.0, 52.0).build();
        LocalDate testDate = LocalDate.of(2026, 5, 25);

        diary.addNutritionElement(testDate, EatingTime.BREAKFAST, apple, 1.0);

        FoodDiaryJsonFormat resultJsonData = strategy.extractJsonData(diary);

        assertEquals(1, resultJsonData.foods().size());
        assertEquals(0, resultJsonData.meals().size());
        assertEquals(0, resultJsonData.recipes().size());

        ConsumedFoodJsonFormat mappedConsumedFood = resultJsonData.foods().get(0);
        assertEquals("2026-05-25", mappedConsumedFood.date());
        assertEquals("BREAKFAST", mappedConsumedFood.eatingTime());
        assertEquals("Apple", mappedConsumedFood.food().description());
    }

    @Test
    void testFillDomain() {
        FoodDiary emptyDiary = new InMemoryFoodDiary();
        FoodJsonFormat jsonApple = new FoodJsonFormat("Fruit", "Apple", 100.0, 52.0, 14.0, 0.2, 0.3);
        ConsumedFoodJsonFormat consumedFood = new ConsumedFoodJsonFormat("2026-05-25", "BREAKFAST", jsonApple);

        FoodDiaryJsonFormat foodDiaryJsonData = new FoodDiaryJsonFormat(
                List.of(consumedFood),
                new ArrayList<>(),
                new ArrayList<>()
        );

        strategy.fillDomain(emptyDiary, foodDiaryJsonData);

        LocalDate expectedDate = LocalDate.of(2026, 5, 25);
        List<Food> loadedFoods = emptyDiary.getFoodsByDateAndEatingTime(expectedDate, EatingTime.BREAKFAST);

        assertEquals(1, loadedFoods.size());
        assertEquals("Apple", loadedFoods.get(0).getId().description());
    }

    @Test
    void testFillDomainWithRecipes() {
        FoodDiary emptyDiary = new InMemoryFoodDiary();
        RecipeJsonFormat jsonRecipe = new RecipeJsonFormat("Pancakes", 4.0, new ArrayList<>());
        ConsumedRecipeJsonFormat consumedRecipe = new ConsumedRecipeJsonFormat("2026-05-25", "DINNER", jsonRecipe);

        FoodDiaryJsonFormat foodDiaryJsonData = new FoodDiaryJsonFormat(
                new ArrayList<>(),
                new ArrayList<>(),
                List.of(consumedRecipe)
        );

        strategy.fillDomain(emptyDiary, foodDiaryJsonData);

        LocalDate expectedDate = LocalDate.of(2026, 5, 25);
        List<Recipe> loadedRecipes = emptyDiary.getRecipesByDateAndEatingTime(expectedDate, EatingTime.DINNER);

        assertEquals(1, loadedRecipes.size());
        assertEquals("Pancakes", loadedRecipes.get(0).getId().name());
    }
}

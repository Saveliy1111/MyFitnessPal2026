package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
public final class DailyFoodDiaryTest {

    private DailyFoodDiary dailyFoodDiary;
    private Food firstFood;
    private Food secondFood;
    private Meal firstMeal;
    private Meal secondMeal;
    private Recipe firstRecipe;

    @BeforeEach
    public void setUp() {
        dailyFoodDiary = new DailyFoodDiary();
        firstFood = Food.builder(new FoodId("apple", "green"), 20, 50)
                .setFats(Optional.of(12.0))
                .setCarbs(Optional.of(14.0))
                .setProtein(Optional.of(13.0))
                .build();

        secondFood = Food.builder(new FoodId("banana", "medium and yellow"),
                        10, 40)
                .setFats(Optional.of(15.0))
                .setCarbs(Optional.of(15.0))
                .setProtein(Optional.of(11.0))
                .build();

        firstMeal = new Meal(new MealId("bolognese", "tomato sauce and meat"));
        secondMeal = new Meal(new MealId("carbonara", "cream sauce and meat"));

        firstMeal.addFood(secondFood, 1.0);
        secondMeal.addFood(firstFood, 1.0);

        firstRecipe = new Recipe(new RecipeId("Pancakes"), 4.0);
        firstRecipe.addIngredient(firstFood, 2.0);
    }

    @Test
    public void testIfConstructorInitializesCorrectly() {
        for (EatingTime eatingTime : EatingTime.values()) {
            assertNotNull(dailyFoodDiary.getFoodsByEatingTime(eatingTime),
                    "foods container should not be null");
            assertTrue(dailyFoodDiary.getFoodsByEatingTime(eatingTime).isEmpty(),
                    "foods container should be empty");

            assertNotNull(dailyFoodDiary.getMealsByEatingTime(eatingTime),
                    "meals container should not be null");
            assertTrue(dailyFoodDiary.getMealsByEatingTime(eatingTime).isEmpty(),
                    "meals container should be empty");

            assertNotNull(dailyFoodDiary.getRecipesByEatingTime(eatingTime),
                    "recipes container should not be null");
            assertTrue(dailyFoodDiary.getRecipesByEatingTime(eatingTime).isEmpty(),
                    "recipes container should be empty");
        }
    }

    @Test
    public void testAddFood() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstFood, 1.0);

        List<Food> foods = dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST);

        assertFalse(foods.isEmpty());
        assertEquals(firstFood.getId(), foods.get(0).getId());
    }

    @Test
    public void testAddMeal() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstMeal, 1.0);

        List<Meal> meals = dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST);

        assertFalse(meals.isEmpty());
        assertEquals(firstMeal.getId(), meals.get(0).getId());
    }

    @Test
    public void testAddRecipe() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstRecipe, 1.0);

        List<Recipe> recipes = dailyFoodDiary.getRecipesByEatingTime(EatingTime.BREAKFAST);

        assertFalse(recipes.isEmpty());
        assertEquals(firstRecipe.getId(), recipes.get(0).getId());
    }

    @Test
    public void testRemoveFood() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstFood, 1.0);
        dailyFoodDiary.removeFood(EatingTime.BREAKFAST, firstFood.getId());

        List<Food> foods = dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST);

        assertTrue(foods.isEmpty());
    }

    @Test
    public void testRemoveFoodThrowsExceptionWhenFoodIsMissing() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstFood, 1.0);

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeFood(EatingTime.BREAKFAST, secondFood.getId()),
                "should throw, this food was not consumed");
    }

    @Test
    public void testRemoveMeal() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstMeal, 1.0);
        dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, firstMeal.getId());

        List<Meal> meals = dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST);

        assertTrue(meals.isEmpty());
    }

    @Test
    public void testRemoveMealThrowsExceptionWhenMealIsMissing() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstMeal, 1.0);

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, secondMeal.getId()),
                "should throw, this meal was not consumed");
    }

    @Test
    public void testRemoveRecipe() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstRecipe, 1.0);
        dailyFoodDiary.removeRecipe(EatingTime.BREAKFAST, firstRecipe.getId());

        List<Recipe> recipes = dailyFoodDiary.getRecipesByEatingTime(EatingTime.BREAKFAST);

        assertTrue(recipes.isEmpty());
    }

    @Test
    public void testRemoveRecipeThrowsExceptionWhenRecipeIsMissing() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstRecipe, 1.0);
        Recipe secondRecipe = new Recipe(new RecipeId("Waffles"), 2.0);

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeRecipe(EatingTime.BREAKFAST, secondRecipe.getId()),
                "should throw, this recipe was not consumed");
    }

    @Test
    public void testGetDailyCaloriesAndMacronutrients() {
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstFood, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.LUNCH, firstMeal, 1.0);

        double calories = dailyFoodDiary.getDailyCalories();
        double protein =  dailyFoodDiary.getDailyProtein();
        double carbs =  dailyFoodDiary.getDailyCarbs();
        double fats =  dailyFoodDiary.getDailyFats();

        double expectedCalories = firstFood.getCalories() + firstMeal.getCalories();
        double expectedProtein = firstFood.getProtein().orElse(0.0) + firstMeal.getProtein().orElse(0.0);
        double expectedCarbs = firstFood.getCarbs().orElse(0.0) + firstMeal.getCarbs().orElse(0.0);
        double expectedFats = firstFood.getFats().orElse(0.0) + firstMeal.getFats().orElse(0.0);

        assertEquals(expectedCalories, calories);
        assertEquals(expectedProtein, protein);
        assertEquals(expectedCarbs, carbs);
        assertEquals(expectedFats, fats);
    }

    @ParameterizedTest
    @EnumSource(EatingTime.class)
    public void testDailyCaloriesByEatingTimeValidEatingTime(EatingTime eatingTime) {
        dailyFoodDiary.addNutritionElement(eatingTime, firstFood, 1.0);
        dailyFoodDiary.addNutritionElement(eatingTime, firstMeal, 1.0);

        double resultCalories = dailyFoodDiary.getDailyCaloriesByEatingTime(eatingTime);

        double expectedCalories = firstFood.getCalories() + firstMeal.getCalories();
        assertEquals(expectedCalories, resultCalories);
    }

    @Test
    public void testDailyCaloriesByEatingTimeNullEatingTime() {
        dailyFoodDiary.addNutritionElement(EatingTime.LUNCH, firstFood, 1.0);

        assertThrows(IllegalArgumentException.class, () -> dailyFoodDiary.getDailyCaloriesByEatingTime(null));
    }

    @Test
    public void testLambdasAndGettersWithMixedElementTypes() {
        Recipe secondRecipe = new Recipe(new RecipeId("Waffles"), 2.0);

        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstFood, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstMeal, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, firstRecipe, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, secondFood, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, secondMeal, 1.0);
        dailyFoodDiary.addNutritionElement(EatingTime.BREAKFAST, secondRecipe, 1.0);


        List<Food> foods = dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST);
        assertEquals(2, foods.size());

        List<Meal> meals = dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST);
        assertEquals(2, meals.size());

        List<Recipe> recipes = dailyFoodDiary.getRecipesByEatingTime(EatingTime.BREAKFAST);
        assertEquals(2, recipes.size());

        dailyFoodDiary.removeFood(EatingTime.BREAKFAST, firstFood.getId());
        dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, firstMeal.getId());
        dailyFoodDiary.removeRecipe(EatingTime.BREAKFAST, firstRecipe.getId());

        assertEquals(1, dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST).size());
        assertEquals(1, dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST).size());
        assertEquals(1, dailyFoodDiary.getRecipesByEatingTime(EatingTime.BREAKFAST).size());
    }

    @Test
    public void testRemoveMethodsThrowExceptionWhenArgumentsAreNull() {
        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeFood(null, firstFood.getId()));
        assertThrows(IllegalArgumentException.class, () -> dailyFoodDiary.removeFood(EatingTime.BREAKFAST, null));

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeMeal(null, firstMeal.getId()));
        assertThrows(IllegalArgumentException.class, () -> dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, null));

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeRecipe(null, firstRecipe.getId()));
        assertThrows(IllegalArgumentException.class, () -> dailyFoodDiary.removeRecipe(EatingTime.BREAKFAST, null));
    }
}

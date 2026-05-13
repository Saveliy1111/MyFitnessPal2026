package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodEntry;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealEntry;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

public final class FoodDiaryTest {
    private FoodDiary foodDiary;
    private Food firstFood;
    private Food secondFood;
    private Meal firstMeal;
    private Meal secondMeal;
    private Recipe firstRecipe;
    private LocalDate today;

    @BeforeEach
    public void setUp() {
        foodDiary = new InMemoryFoodDiary();
        firstFood = Food.builder(new FoodId("apple", "green"), 20, 50)
                .setFats(Optional.of(12.0))
                .setCarbs(Optional.of(14.0))
                .setProtein(Optional.of(13.0))
                .build();

        secondFood = Food.builder(new FoodId("banana", "medium and yellow"), 10, 40)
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

        today = LocalDate.now();
    }

    @Test
    public void testAddFood() {
        foodDiary.addNutritionElement(today, EatingTime.BREAKFAST, firstFood, 1.0);

        List<Food> foods = foodDiary.getFoodsByDateAndEatingTime(today, EatingTime.BREAKFAST);

        assertEquals(1, foods.size());
        assertEquals(firstFood.getId(), foods.get(0).getId());
        assertEquals(firstFood.getServingSize(), foods.get(0).getServingSize());
        assertEquals(firstFood.getCalories(), foods.get(0).getCalories());
    }

    @Test
    public void testAddMeal() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstMeal, 1.0);

        List<Meal> meals = foodDiary.getMealsByDateAndEatingTime(today, EatingTime.LUNCH);

        assertFalse(meals.isEmpty());
        assertEquals(firstMeal.getId(), meals.get(0).getId());
    }

    @Test
    public void testAddRecipe() {
        foodDiary.addNutritionElement(today, EatingTime.DINNER, firstRecipe, 1.0);

        List<Recipe> recipes = foodDiary.getRecipesByDateAndEatingTime(today, EatingTime.DINNER);

        assertFalse(recipes.isEmpty());
        assertEquals(firstRecipe.getId(), recipes.get(0).getId());
    }

    @Test
    public void testRemoveFood() {
        foodDiary.addNutritionElement(today, EatingTime.DINNER, secondFood, 1.0);
        foodDiary.removeNutritionElement(today, EatingTime.DINNER, secondFood.getId());

        List<Food> foods = foodDiary.getFoodsByDateAndEatingTime(today, EatingTime.DINNER);

        assertTrue(foods.isEmpty());
    }

    @Test
    public void testRemoveFoodWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.removeNutritionElement(today, EatingTime.BREAKFAST, firstFood.getId()));
    }

    @Test
    public void testRemoveMeal() {
        foodDiary.addNutritionElement(today, EatingTime.BREAKFAST, firstMeal, 1.0);
        foodDiary.removeNutritionElement(today, EatingTime.BREAKFAST, firstMeal.getId());

        List<Meal> meals = foodDiary.getMealsByDateAndEatingTime(today, EatingTime.BREAKFAST);

        assertTrue(meals.isEmpty());
    }

    @Test
    public void testRemoveMealWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.removeNutritionElement(today, EatingTime.BREAKFAST, firstMeal.getId()));
    }

    @Test
    public void testRemoveRecipe() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstRecipe, 1.0);
        foodDiary.removeNutritionElement(today, EatingTime.LUNCH, firstRecipe.getId());

        List<Recipe> recipes = foodDiary.getRecipesByDateAndEatingTime(today, EatingTime.LUNCH);

        assertTrue(recipes.isEmpty());
    }

    @Test
    public void getDailyCaloriesByDateTest() {
        foodDiary.addNutritionElement(today, EatingTime.BREAKFAST, firstFood, 1.0);
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, secondFood, 1.0);

        double resultCalories = foodDiary.getDailyCaloriesByDate(today);
        double expectedCalories = firstFood.getCalories() + secondFood.getCalories();

        assertEquals(expectedCalories, resultCalories);
    }

    @Test
    public void getDailyCaloriesByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyCaloriesByDate(today));
    }

    @Test
    public void getDailyProteinByDateTest() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstFood, 1.0);
        foodDiary.addNutritionElement(today, EatingTime.DINNER, secondMeal, 1.0);

        double resultProtein = foodDiary.getDailyProteinByDate(today);
        double expectedProtein = firstFood.getProtein().orElse(0.0) + secondMeal.getProtein().orElse(0.0);

        assertEquals(expectedProtein, resultProtein);
    }

    @Test
    public void getDailyProteinByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyProteinByDate(today));
    }

    @Test
    public void getDailyCarbsByDateTest() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstFood, 1.0);
        foodDiary.addNutritionElement(today, EatingTime.DINNER, secondMeal, 1.0);

        double resultCarbs = foodDiary.getDailyCarbsByDate(today);
        double expectedCarbs = firstFood.getCarbs().orElse(0.0) + secondMeal.getCarbs().orElse(0.0);

        assertEquals(expectedCarbs, resultCarbs);
    }

    @Test
    public void getDailyCarbsByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyCarbsByDate(today));
    }

    @Test
    public void getDailyFatsByDateTest() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstFood, 1.0);
        foodDiary.addNutritionElement(today, EatingTime.DINNER, secondMeal, 1.0);

        double resultFats = foodDiary.getDailyFatsByDate(today);
        double expectedFats = firstFood.getFats().orElse(0.0) + secondMeal.getFats().orElse(0.0);

        assertEquals(expectedFats, resultFats);
    }

    @Test
    public void getDailyFatsByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyFatsByDate(today));
    }

    @Test
    public void  getWeeklyCaloriesBreakdownByDateTest() {
        LocalDate monday = LocalDate.of(2026, 5, 25);
        LocalDate wednesday = monday.plusDays(2);
        LocalDate sunday = monday.plusDays(6);

        foodDiary.addNutritionElement(monday, EatingTime.BREAKFAST, firstFood, 1.0);
        foodDiary.addNutritionElement(wednesday, EatingTime.LUNCH, secondFood, 1.0);
        foodDiary.addNutritionElement(sunday, EatingTime.DINNER, firstMeal, 1.0);

        Map<LocalDate, Double> weeklyCalorieBreakdown = foodDiary.getWeeklyCaloriesBreakdownByDate(monday);

        assertEquals(7, weeklyCalorieBreakdown.size(), "Breakdown should contain exactly 7 days.");

        assertEquals(firstFood.getCalories(), weeklyCalorieBreakdown.get(monday));
        assertEquals(secondFood.getCalories(), weeklyCalorieBreakdown.get(wednesday));
        assertEquals(firstMeal.getCalories(), weeklyCalorieBreakdown.get(sunday));

        assertEquals(0.0, weeklyCalorieBreakdown.get(monday.plusDays(1)));
        assertEquals(0.0, weeklyCalorieBreakdown.get(monday.plusDays(3)));
        assertEquals(0.0, weeklyCalorieBreakdown.get(monday.plusDays(4)));
        assertEquals(0.0, weeklyCalorieBreakdown.get(monday.plusDays(5)));
    }

    @Test
    public void getWeeklyCaloriesBreakdownByDateWithEmptyWeekThrowsException() {
        LocalDate monday = LocalDate.of(2026, 5, 25);

        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.getWeeklyCaloriesBreakdownByDate(monday));
    }

    @ParameterizedTest
    @EnumSource(EatingTime.class)
    public void getDailyCaloriesByDateAndEatingTimeValidEatingTime(EatingTime eatingTime) {
        LocalDate testDate = LocalDate.of(2026, 5, 25);
        foodDiary.addNutritionElement(testDate, eatingTime, firstFood, 1.0);
        foodDiary.addNutritionElement(testDate, eatingTime, firstMeal, 1.0);

        double resultCalories = foodDiary.getDailyCaloriesByDateAndEatingTime(testDate, eatingTime);

        double expectedCalories = firstFood.getCalories() + firstMeal.getCalories();
        assertEquals(expectedCalories, resultCalories);
    }

    @Test
    public void getDailyCaloriesByDateAndEatingTimeInvalidDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.getDailyCaloriesByDateAndEatingTime(today, EatingTime.BREAKFAST));
    }

    @Test
    public void getDailyCaloriesByDateAndEatingTimeNullEatingTimeThrowsException() {
        foodDiary.addNutritionElement(today, EatingTime.LUNCH, firstFood, 1.0);
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.getDailyCaloriesByDateAndEatingTime(today, null));
    }

    @Test
    public void testGetAllConsumedFoods() {
        LocalDate testDate1 = LocalDate.of(2026, 5, 25);
        LocalDate testDate2 = LocalDate.of(2026, 5, 26);

        foodDiary.addNutritionElement(testDate1, EatingTime.BREAKFAST, firstFood, 1.0);
        foodDiary.addNutritionElement(testDate2, EatingTime.LUNCH, secondFood, 1.0);

        List<FoodEntry> allFoods = foodDiary.getAllConsumedFoods();

        assertEquals(2, allFoods.size(), "Should return exactly 2 food entries.");

        assertTrue(allFoods.stream().anyMatch(entry ->
                entry.loggedDate().equals(testDate1)
                        && entry.eatingTime() == EatingTime.BREAKFAST
                        && entry.food().getId().equals(firstFood.getId())
        ), "Should contain firstFood for testDate1 at breakfast");

        assertTrue(allFoods.stream().anyMatch(entry ->
                entry.loggedDate().equals(testDate2)
                        && entry.eatingTime() == EatingTime.LUNCH
                        && entry.food().getId().equals(secondFood.getId())
        ), "Should contain secondFood for testDate2 at lunch");
    }

    @Test
    public void testGetAllConsumedMeals() {
        LocalDate testDate1 = LocalDate.of(2026, 5, 25);
        LocalDate testDate2 = LocalDate.of(2026, 5, 24);

        foodDiary.addNutritionElement(testDate1, EatingTime.DINNER, firstMeal, 1.0);
        foodDiary.addNutritionElement(testDate2, EatingTime.SNACKS, secondMeal, 1.0);

        List<MealEntry> allMeals = foodDiary.getAllConsumedMeals();

        assertEquals(2, allMeals.size(), "Should return exactly 2 meal entries.");

        assertTrue(allMeals.stream().anyMatch(entry ->
                entry.loggedDate().equals(testDate1)
                        && entry.eatingTime() == EatingTime.DINNER
                        && entry.meal().getId().equals(firstMeal.getId())
        ), "Should contain firstMeal for testDate1 at dinner");

        assertTrue(allMeals.stream().anyMatch(entry ->
                entry.loggedDate().equals(testDate2)
                        && entry.eatingTime() == EatingTime.SNACKS
                        && entry.meal().getId().equals(secondMeal.getId())
        ), "Should contain secondMeal for testDate2 at snacks");
    }

    @Test
    public void testGetAllConsumedRecipes() {
        LocalDate testDate1 = LocalDate.of(2026, 5, 25);

        foodDiary.addNutritionElement(testDate1, EatingTime.BREAKFAST, firstRecipe, 1.0);

        List<RecipeEntry> allRecipes = foodDiary.getAllConsumedRecipes();

        assertEquals(1, allRecipes.size(), "Should return exactly 1 recipe entry.");

        assertTrue(allRecipes.stream().anyMatch(entry ->
                entry.loggedDate().equals(testDate1)
                        && entry.eatingTime() == EatingTime.BREAKFAST
                        && entry.recipe().getId().equals(firstRecipe.getId())
        ), "Should contain firstRecipe for testDate1 at breakfast");
    }

    @Test
    public void testGetAllConsumedFoodsAndMealsWhenEmpty() {
        List<FoodEntry> allFoods = foodDiary.getAllConsumedFoods();
        List<MealEntry> allMeals = foodDiary.getAllConsumedMeals();
        List<RecipeEntry> allRecipes = foodDiary.getAllConsumedRecipes();

        assertTrue(allFoods.isEmpty(), "Consumed foods list should be empty initially.");
        assertTrue(allMeals.isEmpty(), "Consumed meals list should be empty initially.");
        assertTrue(allRecipes.isEmpty(), "Consumed recipes list should be empty initially.");
    }
}

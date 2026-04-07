package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;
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

        today = LocalDate.now();
    }

    @Test
    public void testAddFood() {
        foodDiary.addFood(today, EatingTime.BREAKFAST, firstFood, 1);

        List<Food> foods = foodDiary.getFoodsByDateAndEatingTime(today, EatingTime.BREAKFAST);

        assertEquals(1, foods.size());
        assertEquals(firstFood.getId(), foods.get(0).getId());
        assertEquals(firstFood.getServingSize(), foods.get(0).getServingSize());
        assertEquals(firstFood.getCalories(), foods.get(0).getCalories());
    }

    @Test
    public void testAddMeal() {
        foodDiary.addMeal(today, EatingTime.LUNCH, firstMeal);

        List<Meal> meals = foodDiary.getMealsByDateAndEatingTime(today, EatingTime.LUNCH);

        assertFalse(meals.isEmpty());
        assertEquals(firstMeal.getId(), meals.get(0).getId());
    }

    @Test
    public void testRemoveFood() {
        foodDiary.addFood(today, EatingTime.DINNER, secondFood, 1);
        foodDiary.removeFood(today, EatingTime.DINNER, secondFood.getId());

        List<Food> foods = foodDiary.getFoodsByDateAndEatingTime(today, EatingTime.DINNER);

        assertTrue(foods.isEmpty());
    }

    @Test
    public void testRemoveFoodWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.removeFood(today, EatingTime.BREAKFAST, firstFood.getId()));
    }

    @Test
    public void testRemoveMeal() {
        foodDiary.addMeal(today, EatingTime.BREAKFAST, firstMeal);
        foodDiary.removeMeal(today, EatingTime.BREAKFAST, firstMeal.getId());

        List<Meal> meals = foodDiary.getMealsByDateAndEatingTime(today, EatingTime.BREAKFAST);

        assertTrue(meals.isEmpty());
    }

    @Test
    public void testRemoveMealWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.removeMeal(today, EatingTime.BREAKFAST, firstMeal.getId()));
    }

    @Test
    public void getDailyCaloriesByDateTest() {
        foodDiary.addFood(today, EatingTime.BREAKFAST, firstFood, 1);
        foodDiary.addFood(today, EatingTime.LUNCH, secondFood, 1);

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
        foodDiary.addFood(today, EatingTime.LUNCH, firstFood, 1);
        foodDiary.addMeal(today, EatingTime.DINNER, secondMeal);

        double resultProtein = foodDiary.getDailyProteinByDate(today);
        double expectedProtein = firstFood.getProtein().orElse(0.0) + secondMeal.getProtein();

        assertEquals(expectedProtein, resultProtein);
    }

    @Test
    public void getDailyProteinByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyProteinByDate(today));
    }

    @Test
    public void getDailyCarbsByDateTest() {
        foodDiary.addFood(today, EatingTime.LUNCH, firstFood, 1);
        foodDiary.addMeal(today, EatingTime.DINNER, secondMeal);

        double resultCarbs = foodDiary.getDailyCarbsByDate(today);
        double expectedCarbs = firstFood.getCarbs().orElse(0.0) + secondMeal.getCarbs();

        assertEquals(expectedCarbs, resultCarbs);
    }

    @Test
    public void getDailyCarbsByDateWithNonExistingDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> foodDiary.getDailyCarbsByDate(today));
    }

    @Test
    public void getDailyFatsByDateTest() {
        foodDiary.addFood(today, EatingTime.LUNCH, firstFood, 1);
        foodDiary.addMeal(today, EatingTime.DINNER, secondMeal);

        double resultFats = foodDiary.getDailyFatsByDate(today);
        double expectedFats = firstFood.getFats().orElse(0.0) + secondMeal.getFats();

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

        foodDiary.addFood(monday, EatingTime.BREAKFAST, firstFood, 1);
        foodDiary.addFood(wednesday, EatingTime.LUNCH, secondFood, 1);
        foodDiary.addMeal(sunday, EatingTime.DINNER, firstMeal);

        Map<LocalDate, Double> weeklyCalorieBreakdown = foodDiary.getWeeklyCaloriesBreakdownByDate(monday);

        assertEquals(7, weeklyCalorieBreakdown.size(), "Breakdown should contain exactly 7 days.");

        assertEquals(firstFood.getCalories(), weeklyCalorieBreakdown.get(monday));
        assertEquals(secondFood.getCalories(), weeklyCalorieBreakdown.get(wednesday));
        assertEquals(firstMeal.getCaloriesInMeal(), weeklyCalorieBreakdown.get(sunday));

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
        foodDiary.addFood(testDate, eatingTime, firstFood, 1);
        foodDiary.addMeal(testDate, eatingTime, firstMeal);

        double resultCalories = foodDiary.getDailyCaloriesByDateAndEatingTime(testDate, eatingTime);

        double expectedCalories = firstFood.getCalories() + firstMeal.getCaloriesInMeal();
        assertEquals(expectedCalories, resultCalories);
    }

    @Test
    public void getDailyCaloriesByDateAndEatingTimeInvalidDateThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.getDailyCaloriesByDateAndEatingTime(today, EatingTime.BREAKFAST));
    }

    @Test
    public void getDailyCaloriesByDateAndEatingTimeNullEatingTimeThrowsException() {
        foodDiary.addFood(today, EatingTime.LUNCH, firstFood, 1);
        assertThrows(IllegalArgumentException.class,
                () -> foodDiary.getDailyCaloriesByDateAndEatingTime(today, null));
    }

    @Test
    public void testGetAllConsumedFoods() {
        LocalDate testDate1 = LocalDate.of(2026, 5, 25);
        LocalDate testDate2 = LocalDate.of(2026, 5, 26);

        foodDiary.addFood(testDate1, EatingTime.BREAKFAST, firstFood, 1.0);
        foodDiary.addFood(testDate2, EatingTime.LUNCH, secondFood, 1.0);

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

        foodDiary.addMeal(testDate1, EatingTime.DINNER, firstMeal);
        foodDiary.addMeal(testDate2, EatingTime.SNACKS, secondMeal);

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
    public void testGetAllConsumedFoodsAndMealsWhenEmpty() {
        List<FoodEntry> allFoods = foodDiary.getAllConsumedFoods();
        List<MealEntry> allMeals = foodDiary.getAllConsumedMeals();

        assertTrue(allFoods.isEmpty(), "Consumed foods list should be empty initially.");
        assertTrue(allMeals.isEmpty(), "Consumed meals list should be empty initially.");
    }

}

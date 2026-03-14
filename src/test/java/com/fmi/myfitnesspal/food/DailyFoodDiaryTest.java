package com.fmi.myfitnesspal.food;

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

    @BeforeEach
    public void setUp() {
        dailyFoodDiary = new DailyFoodDiary();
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
    }

    @Test
    public void testIfConstructorInitializesCorrectly() {
        for (EatingTime eatingTime : EatingTime.values()) {
            assertNotNull(dailyFoodDiary.getFoodsByEatingTime(eatingTime), "foods container should not be null");
            assertTrue(dailyFoodDiary.getFoodsByEatingTime(eatingTime).isEmpty(), "foods container should be empty");

            assertNotNull(dailyFoodDiary.getMealsByEatingTime(eatingTime), "meals container should not be null");
            assertTrue(dailyFoodDiary.getMealsByEatingTime(eatingTime).isEmpty(), "meals container should be empty");
        }
    }

    @Test
    public void testGetFoodsMap() {
        assertNotNull(dailyFoodDiary.getFoods(), "foods should not be null");
    }

    @Test
    public void testAddFood() {
        dailyFoodDiary.addFood(EatingTime.BREAKFAST, firstFood, 1.0);

        List<Food> foods = dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST);

        assertFalse(foods.isEmpty());
        assertEquals(firstFood.getId(), foods.get(0).getId());
    }

    @Test
    public void testAddMeal() {
        dailyFoodDiary.addMeal(EatingTime.BREAKFAST, firstMeal);

        List<Meal> meals = dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST);

        assertFalse(meals.isEmpty());
        assertEquals(firstMeal.getId(), meals.get(0).getId());
    }

    @Test
    public void testRemoveFood() {
        dailyFoodDiary.addFood(EatingTime.BREAKFAST, firstFood, 1.0);
        dailyFoodDiary.removeFood(EatingTime.BREAKFAST, firstFood.getId());

        List<Food> foods = dailyFoodDiary.getFoodsByEatingTime(EatingTime.BREAKFAST);

        assertTrue(foods.isEmpty());
    }


    @Test
    public void testRemoveFoodThrowsExceptionWhenFoodIsMissing() {
        dailyFoodDiary.addFood(EatingTime.BREAKFAST, firstFood, 1.0);

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeFood(EatingTime.BREAKFAST, secondFood.getId()),
                "should throw, this food was not consumed");
    }

    @Test
    public void testRemoveMeal() {
        dailyFoodDiary.addMeal(EatingTime.BREAKFAST, firstMeal);
        dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, firstMeal.getId());

        List<Meal> meals = dailyFoodDiary.getMealsByEatingTime(EatingTime.BREAKFAST);

        assertTrue(meals.isEmpty());
    }

    @Test
    public void testRemoveMealThrowsExceptionWhenMEalIsMissing() {
        dailyFoodDiary.addMeal(EatingTime.BREAKFAST, firstMeal);

        assertThrows(IllegalArgumentException.class,
                () -> dailyFoodDiary.removeMeal(EatingTime.BREAKFAST, secondMeal.getId()),
                "should throw, this meal was not consumed");
    }

    @Test
    public void testGetDailyCaloriesAndMacronutrients() {
        dailyFoodDiary.addFood(EatingTime.BREAKFAST, firstFood, 1.0);
        dailyFoodDiary.addMeal(EatingTime.LUNCH, firstMeal);

        double calories = dailyFoodDiary.getDailyCalories();
        double protein =  dailyFoodDiary.getDailyProtein();
        double carbs =  dailyFoodDiary.getDailyCarbs();
        double fats =  dailyFoodDiary.getDailyFats();

        double expectedCalories = firstFood.getCalories() + firstMeal.getCaloriesInMeal();
        double expectedProtein = firstFood.getProtein().orElse(0.0) + firstMeal.getProtein();
        double expectedCarbs = firstFood.getCarbs().orElse(0.0) + firstMeal.getCarbs();
        double expectedFats = firstFood.getFats().orElse(0.0) + firstMeal.getFats();

        assertEquals(expectedCalories, calories);
        assertEquals(expectedProtein, protein);
        assertEquals(expectedCarbs, carbs);
        assertEquals(expectedFats, fats);
    }

    @ParameterizedTest
    @EnumSource(EatingTime.class)
    public void testDailyCaloriesByEatingTimeValidEatingTime(EatingTime eatingTime) {
        dailyFoodDiary.addFood(eatingTime, firstFood, 1.0);
        dailyFoodDiary.addMeal(eatingTime, firstMeal);

        double resultCalories = dailyFoodDiary.getDailyCaloriesByEatingTime(eatingTime);

        double expectedCalories = firstFood.getCalories() + firstMeal.getCaloriesInMeal();
        assertEquals(expectedCalories, resultCalories);
    }

    @Test
    public void testDailyCaloriesByEatingTimeNullEatingTime() {
        dailyFoodDiary.addFood(EatingTime.LUNCH, firstFood, 1.0);

        assertThrows(IllegalArgumentException.class, () -> dailyFoodDiary.getDailyCaloriesByEatingTime(null));
    }
}


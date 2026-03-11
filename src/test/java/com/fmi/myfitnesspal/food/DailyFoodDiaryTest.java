package com.fmi.myfitnesspal.food;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public final class DailyFoodDiaryTest extends DailyFoodDiaryBase {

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
        firstMeal.addFood(secondFood, 1.0);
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
}


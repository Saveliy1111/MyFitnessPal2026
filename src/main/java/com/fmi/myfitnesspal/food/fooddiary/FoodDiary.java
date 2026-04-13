package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FoodDiary {
    void addFood(LocalDate date, EatingTime eatingTime, Food food, double servingSize);
    void removeFood(LocalDate date, EatingTime eatingTime, FoodId foodId);
    void addMeal(LocalDate date, EatingTime eatingTime, Meal meal);
    void removeMeal(LocalDate date, EatingTime eatingTime, MealId mealId);

    List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime);
    List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime);
    double getDailyCaloriesByDate(LocalDate date);
    double getDailyProteinByDate(LocalDate date);
    double getDailyCarbsByDate(LocalDate date);
    double getDailyFatsByDate(LocalDate date);
    Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate startDate);
    double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime);

    List<FoodEntry> getAllConsumedFoods();
    List<MealEntry> getAllConsumedMeals();
}

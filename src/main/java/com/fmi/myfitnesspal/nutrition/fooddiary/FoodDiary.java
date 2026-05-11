package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.NutritionElement;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodEntry;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealEntry;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Main interface for the application's food diary.
 * Uses NutritionElement for a unified approach to adding consumed items.
 */
public interface FoodDiary {

    void addNutritionElement(LocalDate date, EatingTime eatingTime, NutritionElement element, double servings);
    void addNutritionElement(LocalDate date, EatingTime eatingTime, NutritionElement element);

    void removeNutritionElement(LocalDate date, EatingTime eatingTime, FoodId foodId);
    void removeNutritionElement(LocalDate date, EatingTime eatingTime, MealId mealId);
    void removeNutritionElement(LocalDate date, EatingTime eatingTime, RecipeId recipeId);

    List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime);
    List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime);
    List<Recipe> getRecipesByDateAndEatingTime(LocalDate date, EatingTime eatingTime);

    double getDailyCaloriesByDate(LocalDate date);
    double getDailyProteinByDate(LocalDate date);
    double getDailyCarbsByDate(LocalDate date);
    double getDailyFatsByDate(LocalDate date);
    Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate startDate);
    double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime);

    List<FoodEntry> getAllConsumedFoods();

    List<MealEntry> getAllConsumedMeals();

    List<RecipeEntry> getAllConsumedRecipes();
}

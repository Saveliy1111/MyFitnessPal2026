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
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ProxyFoodDiary implements FoodDiary, ClearableContainer {
    private final UserBoundResource<FoodDiary> foodDiaryManager;

    public ProxyFoodDiary(UserBoundResource<FoodDiary> foodDiaryManager) {
        this.foodDiaryManager = foodDiaryManager;
    }

    @Override
    public void addNutritionElement(LocalDate date, EatingTime eatingTime,
                                    NutritionElement element, double servingSize) {
        foodDiaryManager.getActiveResource().addNutritionElement(date, eatingTime, element, servingSize);
    }

    @Override
    public void removeFood(LocalDate date, EatingTime eatingTime, FoodId foodId) {
        foodDiaryManager.getActiveResource().removeFood(date, eatingTime, foodId);
    }

    @Override
    public void removeMeal(LocalDate date, EatingTime eatingTime, MealId mealId) {
        foodDiaryManager.getActiveResource().removeMeal(date, eatingTime, mealId);
    }

    @Override
    public void removeRecipe(LocalDate date, EatingTime eatingTime, RecipeId recipeId) {
        foodDiaryManager.getActiveResource().removeRecipe(date, eatingTime, recipeId);
    }

    @Override
    public List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResource().getFoodsByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResource().getMealsByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public List<Recipe> getRecipesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResource().getRecipesByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public double getDailyCaloriesByDate(LocalDate date) {
        return foodDiaryManager.getActiveResource().getDailyCaloriesByDate(date);
    }

    @Override
    public double getDailyProteinByDate(LocalDate date) {
        return foodDiaryManager.getActiveResource().getDailyProteinByDate(date);
    }

    @Override
    public double getDailyCarbsByDate(LocalDate date) {
        return foodDiaryManager.getActiveResource().getDailyCarbsByDate(date);
    }

    @Override
    public double getDailyFatsByDate(LocalDate date) {
        return foodDiaryManager.getActiveResource().getDailyFatsByDate(date);
    }

    @Override
    public Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate startDate) {
        return foodDiaryManager.getActiveResource().getWeeklyCaloriesBreakdownByDate(startDate);
    }

    @Override
    public double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResource().getDailyCaloriesByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public List<FoodEntry> getAllConsumedFoods() {
        return foodDiaryManager.getActiveResource().getAllConsumedFoods();
    }

    @Override
    public List<MealEntry> getAllConsumedMeals() {
        return foodDiaryManager.getActiveResource().getAllConsumedMeals();
    }

    @Override
    public List<RecipeEntry> getAllConsumedRecipes() {
        return foodDiaryManager.getActiveResource().getAllConsumedRecipes();
    }

    @Override
    public void clear() {
        FoodDiary currentFoodDiary = foodDiaryManager.getActiveResource();
        if (currentFoodDiary instanceof ClearableContainer clearableDiary) {
            clearableDiary.clear();
        }
    }
}

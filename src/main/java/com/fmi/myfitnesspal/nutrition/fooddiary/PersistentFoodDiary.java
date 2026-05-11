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
import com.fmi.myfitnesspal.storage.DataStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class PersistentFoodDiary implements FoodDiary {

    private final FoodDiary memoryFoodDiary;
    private final DataStorage<FoodDiary> consumedFoodStorage;
    private final Path filePath;

    public PersistentFoodDiary(FoodDiary memoryFoodDiary, DataStorage<FoodDiary> consumedFoodStorage, Path filePath) {
        this.memoryFoodDiary = memoryFoodDiary;
        this.consumedFoodStorage = consumedFoodStorage;
        this.filePath = filePath;

        loadFromFile();
    }

    @Override
    public void addNutritionElement(LocalDate date, EatingTime time, NutritionElement element, double servingSize) {
        memoryFoodDiary.addNutritionElement(date, time, element, servingSize);
        saveToFile();
    }

    @Override
    public void addNutritionElement(LocalDate date, EatingTime time, NutritionElement element) {
        memoryFoodDiary.addNutritionElement(date, time, element);
        saveToFile();
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime time, FoodId foodId) {
        memoryFoodDiary.removeNutritionElement(date, time, foodId);
        saveToFile();
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime time, MealId mealId) {
        memoryFoodDiary.removeNutritionElement(date, time, mealId);
        saveToFile();
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime time, RecipeId recipeId) {
        memoryFoodDiary.removeNutritionElement(date, time, recipeId);
        saveToFile();
    }

    @Override
    public List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime time) {
        return memoryFoodDiary.getFoodsByDateAndEatingTime(date, time);
    }

    @Override
    public List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime time) {
        return memoryFoodDiary.getMealsByDateAndEatingTime(date, time);
    }

    @Override
    public List<Recipe> getRecipesByDateAndEatingTime(LocalDate date, EatingTime time) {
        return memoryFoodDiary.getRecipesByDateAndEatingTime(date, time);
    }

    @Override
    public double getDailyCaloriesByDate(LocalDate date) {
        return memoryFoodDiary.getDailyCaloriesByDate(date);
    }

    @Override
    public double getDailyProteinByDate(LocalDate date) {
        return memoryFoodDiary.getDailyProteinByDate(date);
    }

    @Override
    public double getDailyCarbsByDate(LocalDate date) {
        return memoryFoodDiary.getDailyCarbsByDate(date);
    }

    @Override
    public double getDailyFatsByDate(LocalDate date) {
        return memoryFoodDiary.getDailyFatsByDate(date);
    }

    @Override
    public Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate startDate) {
        return memoryFoodDiary.getWeeklyCaloriesBreakdownByDate(startDate);
    }

    @Override
    public double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime time) {
        return memoryFoodDiary.getDailyCaloriesByDateAndEatingTime(date, time);
    }

    @Override
    public List<FoodEntry> getAllConsumedFoods() {
        return memoryFoodDiary.getAllConsumedFoods();
    }

    @Override
    public List<MealEntry> getAllConsumedMeals() {
        return memoryFoodDiary.getAllConsumedMeals();
    }

    @Override
    public List<RecipeEntry> getAllConsumedRecipes() {
        return memoryFoodDiary.getAllConsumedRecipes();
    }

    private void saveToFile() {
        try {
            consumedFoodStorage.save(memoryFoodDiary, filePath);
        } catch (IOException e) {
            System.err.println("Error saving food diary to file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.consumedFoodStorage.load(this.memoryFoodDiary, this.filePath);
        } catch (IOException e) {
            System.err.println("Note: Could not load initial food diary. Reason: " + e.getMessage());
        }
    }
}

package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;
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
    public void addFood(LocalDate date, EatingTime time, Food food, double servingSize) {
        memoryFoodDiary.addFood(date, time, food, servingSize);
        saveToFile();
    }

    @Override
    public void removeFood(LocalDate date, EatingTime time, FoodId foodId) {
        memoryFoodDiary.removeFood(date, time, foodId);
        saveToFile();
    }

    @Override
    public void addMeal(LocalDate date, EatingTime time, Meal meal) {
        memoryFoodDiary.addMeal(date, time, meal);
        saveToFile();
    }

    @Override
    public void removeMeal(LocalDate date, EatingTime time, MealId mealId) {
        memoryFoodDiary.removeMeal(date, time, mealId);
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

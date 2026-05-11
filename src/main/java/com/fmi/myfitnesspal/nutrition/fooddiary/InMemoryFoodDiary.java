package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.constants.GlobalConstants;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.constants.GlobalConstants.EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE;

public final class InMemoryFoodDiary implements FoodDiary {
    private final Map<LocalDate, DailyFoodDiary> diary;

    public InMemoryFoodDiary() {
        this.diary = new HashMap<>();
    }

    public Map<LocalDate, DailyFoodDiary> getDiary() {
        return Collections.unmodifiableMap(this.diary);
    }

    @Override
    public void addNutritionElement(LocalDate date, EatingTime eatingTime, NutritionElement element, double servings) {
        if (isDailyDiaryEmpty(date)) {
            this.diary.put(date, new DailyFoodDiary());
        }
        this.diary.get(date).addNutritionElement(eatingTime, element, servings);
    }

    @Override
    public void addNutritionElement(LocalDate date, EatingTime eatingTime, NutritionElement element) {
        if (isDailyDiaryEmpty(date)) {
            this.diary.put(date, new DailyFoodDiary());
        }
        this.diary.get(date).addNutritionElement(eatingTime, element);
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime eatingTime, FoodId foodId) {
        validateDate(date);
        this.diary.get(date).removeNutritionElement(eatingTime, foodId);
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime eatingTime, MealId mealId) {
        validateDate(date);
        this.diary.get(date).removeNutritionElement(eatingTime, mealId);
    }

    @Override
    public void removeNutritionElement(LocalDate date, EatingTime eatingTime, RecipeId recipeId) {
        validateDate(date);
        this.diary.get(date).removeNutritionElement(eatingTime, recipeId);
    }

    @Override
    public List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getFoodsByEatingTime(eatingTime);
    }

    @Override
    public List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getMealsByEatingTime(eatingTime);
    }

    @Override
    public List<Recipe> getRecipesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getRecipesByEatingTime(eatingTime);
    }

    @Override
    public double getDailyCaloriesByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyCalories();
    }

    @Override
    public double getDailyProteinByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyProtein();
    }

    @Override
    public double getDailyCarbsByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyCarbs();
    }

    @Override
    public double getDailyFatsByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyFats();
    }

    @Override
    public double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getDailyCaloriesByEatingTime(eatingTime);
    }

    @Override
    public Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate mondayDate) {
        Map<LocalDate, Double> weeklyCaloriesBreakdown = new LinkedHashMap<>();
        double totalWeeklyCalories = 0;

        for (int dayCounter = 0; dayCounter < 7; dayCounter++) {
            LocalDate currentDay = mondayDate.plusDays(dayCounter);
            double dailyCalories = 0;

            if (diary.containsKey(currentDay)) {
                dailyCalories = diary.get(currentDay).getDailyCalories();
            }

            weeklyCaloriesBreakdown.put(currentDay, dailyCalories);
            totalWeeklyCalories += dailyCalories;
        }

        if (totalWeeklyCalories == 0) {
            throw new IllegalArgumentException(EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE);
        }

        return weeklyCaloriesBreakdown;
    }

    @Override
    public List<FoodEntry> getAllConsumedFoods() {
        List<FoodEntry> allFoodEntries = new ArrayList<>();
        for (Map.Entry<LocalDate, DailyFoodDiary> foodDiaryEntry : diary.entrySet()) {
            LocalDate entryDate = foodDiaryEntry.getKey();
            DailyFoodDiary dailyFoodDiary = foodDiaryEntry.getValue();

            for (EatingTime eatingTime : EatingTime.values()) {
                for (Food food : dailyFoodDiary.getFoodsByEatingTime(eatingTime)) {
                    allFoodEntries.add(new FoodEntry(entryDate, eatingTime, food));
                }
            }
        }
        return allFoodEntries;
    }

    @Override
    public List<MealEntry> getAllConsumedMeals() {
        List<MealEntry> allMealEntries = new ArrayList<>();
        for (Map.Entry<LocalDate, DailyFoodDiary> foodDiaryEntry : diary.entrySet()) {
            LocalDate entryDate = foodDiaryEntry.getKey();
            DailyFoodDiary dailyFoodDiary = foodDiaryEntry.getValue();

            for (EatingTime eatingTime : EatingTime.values()) {
                for (Meal meal : dailyFoodDiary.getMealsByEatingTime(eatingTime)) {
                    allMealEntries.add(new MealEntry(entryDate, eatingTime, meal));
                }
            }
        }
        return allMealEntries;
    }

    @Override
    public List<RecipeEntry> getAllConsumedRecipes() {
        List<RecipeEntry> allRecipeEntries = new ArrayList<>();
        for (Map.Entry<LocalDate, DailyFoodDiary> foodDiaryEntry : diary.entrySet()) {
            LocalDate entryDate = foodDiaryEntry.getKey();
            DailyFoodDiary dailyFoodDiary = foodDiaryEntry.getValue();

            for (EatingTime eatingTime : EatingTime.values()) {
                for (Recipe recipe : dailyFoodDiary.getRecipesByEatingTime(eatingTime)) {
                    allRecipeEntries.add(new RecipeEntry(entryDate, eatingTime, recipe));
                }
            }
        }
        return allRecipeEntries;
    }

    private boolean isDailyDiaryEmpty(LocalDate date) {
        return !this.diary.containsKey(date);
    }

    private void validateDate(LocalDate date) {
        if (isDailyDiaryEmpty(date)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE);
        }
    }
}

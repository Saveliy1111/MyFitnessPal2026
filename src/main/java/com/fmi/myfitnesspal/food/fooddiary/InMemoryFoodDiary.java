package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.food.DailyFoodDiary;
import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fmi.myfitnesspal.constants.GlobalConstants.EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE;

public final class InMemoryFoodDiary implements FoodDiary {
    private Map<LocalDate, DailyFoodDiary> diary;

    public InMemoryFoodDiary() {
        this.diary = new HashMap<>();
    }

    public Map<LocalDate, DailyFoodDiary> getDiary() {
        return Collections.unmodifiableMap(this.diary);
    }

    public void removeFood(LocalDate date, EatingTime eatingTime, FoodId foodId) {
        validateDate(date);
        this.diary.get(date).removeFood(eatingTime, foodId);
    }

    public void removeMeal(LocalDate date, EatingTime eatingTime, MealId id) {
        validateDate(date);
        this.diary.get(date).removeMeal(eatingTime, id);
    }

    public void addFood(LocalDate date, EatingTime eatingTime, Food food, double numberOfServings) {

        if (isDailyDiaryEmpty(date)) {
            this.diary.put(date, new DailyFoodDiary());
        }

        this.diary.get(date).addFood(eatingTime, food, numberOfServings);
    }

    public void addMeal(LocalDate date, EatingTime eatingTime, Meal meal) {

        if (isDailyDiaryEmpty(date)) {
            this.diary.put(date, new DailyFoodDiary());
        }

        this.diary.get(date).addMeal(eatingTime, meal);
    }

    public double getDailyCaloriesByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyCalories();
    }

    public double getDailyProteinByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyProtein();
    }

    public double getDailyCarbsByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyCarbs();
    }

    public double getDailyFatsByDate(LocalDate date) {
        validateDate(date);
        return this.diary.get(date).getDailyFats();
    }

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

    public List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getFoodsByEatingTime(eatingTime);
    }

    public List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getMealsByEatingTime(eatingTime);
    }

    public double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        validateDate(date);
        return this.diary.get(date).getDailyCaloriesByEatingTime(eatingTime);
    }

    public List<FoodEntry> getAllConsumedFoods() {
        List<FoodEntry> allFoodEntries = new ArrayList<>();

        for (Map.Entry<LocalDate, DailyFoodDiary> foodDiaryEntry : diary.entrySet()) {
            LocalDate entryDate = foodDiaryEntry.getKey();
            DailyFoodDiary dailyFoodDiary = foodDiaryEntry.getValue();

            for (EatingTime eatingTime : EatingTime.values()) {
                for (Food food : dailyFoodDiary.getFoodsByEatingTime(eatingTime)) {
                    FoodEntry foodEntry = new FoodEntry(entryDate, eatingTime, food);

                    allFoodEntries.add(foodEntry);
                }
            }
        }
        return allFoodEntries;
    }

    public List<MealEntry> getAllConsumedMeals() {
        List<MealEntry> allMealEntries = new ArrayList<>();

        for (Map.Entry<LocalDate, DailyFoodDiary> foodDiaryEntry : diary.entrySet()) {
            LocalDate entryDate = foodDiaryEntry.getKey();
            DailyFoodDiary dailyFoodDiary = foodDiaryEntry.getValue();

            for (EatingTime eatingTime : EatingTime.values()) {
                for (Meal meal : dailyFoodDiary.getMealsByEatingTime(eatingTime)) {
                    MealEntry mealEntry = new MealEntry(entryDate, eatingTime, meal);

                    allMealEntries.add(mealEntry);
                }
            }
        }
        return allMealEntries;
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

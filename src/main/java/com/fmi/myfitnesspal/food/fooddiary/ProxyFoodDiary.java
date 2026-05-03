package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ProxyFoodDiary implements FoodDiary {
    private UserBoundResource<FoodDiary> foodDiaryManager;

    public ProxyFoodDiary(UserBoundResource<FoodDiary> foodDiaryManager) {
        this.foodDiaryManager = foodDiaryManager;
    }

    @Override
    public void addFood(LocalDate date, EatingTime eatingTime, Food food, double servingSize) {
        foodDiaryManager.getActiveResource().addFood(date, eatingTime, food, servingSize);
    }

    @Override
    public void removeFood(LocalDate date, EatingTime eatingTime, FoodId foodId) {
        foodDiaryManager.getActiveResource().removeFood(date, eatingTime, foodId);
    }

    @Override
    public void addMeal(LocalDate date, EatingTime eatingTime, Meal meal) {
        foodDiaryManager.getActiveResource().addMeal(date, eatingTime, meal);
    }

    @Override
    public void removeMeal(LocalDate date, EatingTime eatingTime, MealId mealId) {
        foodDiaryManager.getActiveResource().removeMeal(date, eatingTime, mealId);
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
}

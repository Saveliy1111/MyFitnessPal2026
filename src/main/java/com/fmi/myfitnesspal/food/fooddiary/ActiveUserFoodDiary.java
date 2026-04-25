package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ActiveUserFoodDiary implements FoodDiary {
    private UserResourceContainerManager<FoodDiary> foodDiaryManager;

    public ActiveUserFoodDiary(UserResourceContainerManager<FoodDiary> foodDiaryManager) {
        this.foodDiaryManager = foodDiaryManager;
    }

    @Override
    public void addFood(LocalDate date, EatingTime eatingTime, Food food, double servingSize) {
        foodDiaryManager.getActiveResourceContainer().addFood(date, eatingTime, food, servingSize);
    }

    @Override
    public void removeFood(LocalDate date, EatingTime eatingTime, FoodId foodId) {
        foodDiaryManager.getActiveResourceContainer().removeFood(date, eatingTime, foodId);
    }

    @Override
    public void addMeal(LocalDate date, EatingTime eatingTime, Meal meal) {
        foodDiaryManager.getActiveResourceContainer().addMeal(date, eatingTime, meal);
    }

    @Override
    public void removeMeal(LocalDate date, EatingTime eatingTime, MealId mealId) {
        foodDiaryManager.getActiveResourceContainer().removeMeal(date, eatingTime, mealId);
    }

    @Override
    public List<Food> getFoodsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResourceContainer().getFoodsByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public List<Meal> getMealsByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResourceContainer().getMealsByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public double getDailyCaloriesByDate(LocalDate date) {
        return foodDiaryManager.getActiveResourceContainer().getDailyCaloriesByDate(date);
    }

    @Override
    public double getDailyProteinByDate(LocalDate date) {
        return foodDiaryManager.getActiveResourceContainer().getDailyProteinByDate(date);
    }

    @Override
    public double getDailyCarbsByDate(LocalDate date) {
        return foodDiaryManager.getActiveResourceContainer().getDailyCarbsByDate(date);
    }

    @Override
    public double getDailyFatsByDate(LocalDate date) {
        return foodDiaryManager.getActiveResourceContainer().getDailyFatsByDate(date);
    }

    @Override
    public Map<LocalDate, Double> getWeeklyCaloriesBreakdownByDate(LocalDate startDate) {
        return foodDiaryManager.getActiveResourceContainer().getWeeklyCaloriesBreakdownByDate(startDate);
    }

    @Override
    public double getDailyCaloriesByDateAndEatingTime(LocalDate date, EatingTime eatingTime) {
        return foodDiaryManager.getActiveResourceContainer().getDailyCaloriesByDateAndEatingTime(date, eatingTime);
    }

    @Override
    public List<FoodEntry> getAllConsumedFoods() {
        return foodDiaryManager.getActiveResourceContainer().getAllConsumedFoods();
    }

    @Override
    public List<MealEntry> getAllConsumedMeals() {
        return foodDiaryManager.getActiveResourceContainer().getAllConsumedMeals();
    }
}

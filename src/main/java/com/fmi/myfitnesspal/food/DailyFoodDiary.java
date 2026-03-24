package com.fmi.myfitnesspal.food;

import com.fmi.myfitnesspal.constants.GlobalConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Function;

public final class DailyFoodDiary {

    private final Map<EatingTime, ArrayList<Food>> foods;
    private final Map<EatingTime, ArrayList<Meal>> meals;

    public DailyFoodDiary() {
        this.foods = new HashMap<>();
        this.meals = new HashMap<>();

        for (EatingTime eatingTime : EatingTime.values()) {
            this.foods.put(eatingTime, new ArrayList<>());
            this.meals.put(eatingTime, new ArrayList<>());
        }
    }

    public Map<EatingTime, ArrayList<Food>> getFoods() {
        return foods;
    }

    public void removeFood(EatingTime eatingTime, FoodId id) {
        if (foodIsMissing(eatingTime, id)) {
            throw new IllegalArgumentException(GlobalConstants.FOOD_NOT_CONSUMED_MESSAGE);
        }

        this.foods.get(eatingTime).removeIf(food -> food.getId().equals(id));
    }

    public void removeMeal(EatingTime eatingTime, MealId id) {
        if (mealIsMissing(eatingTime, id)) {
            throw new IllegalArgumentException(GlobalConstants.MEAL_NOT_CONSUMED_MESSAGE);
        }

        this.meals.get(eatingTime).removeIf(meal -> meal.getId().equals(id));
    }

    public void addFood(EatingTime eatingTime, Food food, double numberOfServings) {
        Food modifiedFood = FoodCalculator.recalculateFoodParameters(food, numberOfServings);
        this.foods.get(eatingTime).add(modifiedFood);
    }

    public void addMeal(EatingTime eatingTime, Meal meal) {
        this.meals.get(eatingTime).add(meal);
    }

    public List<Meal> getMealsByEatingTime(EatingTime eatingTime) {
        return Collections.unmodifiableList(this.meals.get(eatingTime));
    }

    public List<Food> getFoodsByEatingTime(EatingTime eatingTime) {
        return Collections.unmodifiableList(this.foods.get(eatingTime));
    }

    public double getDailyCalories() {
        double dailyCalories = 0;

        for (EatingTime eatingTime : EatingTime.values()) {
            dailyCalories += getDailyCaloriesByEatingTime(eatingTime);
        }
        return dailyCalories;
    }

    public double getDailyCaloriesByEatingTime(EatingTime eatingTime) {
        if (eatingTime == null) {
            throw new IllegalArgumentException("Eating time cannot be null");
        }

        double dailyCalories = 0;

        List<Food> foodsEaten = this.foods.get(eatingTime);
        for (Food food : foodsEaten) {
            dailyCalories += food.getCalories();
        }

        List<Meal> mealsEaten = this.meals.get(eatingTime);
        for (Meal meal : mealsEaten) {
            dailyCalories += meal.getCaloriesInMeal();
        }
        return dailyCalories;
    }

    public double getDailyProtein() {
        return getDailyMacroNutrient(Food::getProtein, Meal::getProtein);
    }

    public double getDailyCarbs() {
        return getDailyMacroNutrient(Food::getCarbs, Meal::getCarbs);
    }

    public double getDailyFats() {
        return getDailyMacroNutrient(Food::getFats, Meal::getFats);
    }

    private double getDailyMacroNutrient(Function<Food, Optional<Double>> foodMacroExtractor,
                                         Function<Meal, Double> mealMacroExtractor) {

        double dailyMacroNutrient = 0;

        for (EatingTime eatingTime : EatingTime.values()) {
            List<Food> foodsEaten = this.foods.get(eatingTime);
            for (Food food : foodsEaten) {
                dailyMacroNutrient += foodMacroExtractor.apply(food).orElse(0.0);
            }

            List<Meal> mealsThisFood = this.meals.get(eatingTime);
            for (Meal meal : mealsThisFood) {
                dailyMacroNutrient += mealMacroExtractor.apply(meal);
            }
        }
        return dailyMacroNutrient;
    }

    private boolean foodIsMissing(EatingTime eatingTime, FoodId id) {
        return this.foods.get(eatingTime).stream().noneMatch(food -> food.getId().equals(id));
    }

    private boolean mealIsMissing(EatingTime eatingTime, MealId id) {
        return this.meals.get(eatingTime).stream().noneMatch(meal -> meal.getId().equals(id));
    }
}

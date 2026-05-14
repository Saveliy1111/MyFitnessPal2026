package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;

/**
 * Defines the contract for a container that manages meals.
 */
public interface MealPool {

    void addMeal(Meal toAdd);

    Meal getMeal(MealId targetId);

    java.util.Collection<Meal> getAllMeals();
}

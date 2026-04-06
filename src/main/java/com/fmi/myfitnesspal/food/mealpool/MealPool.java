package com.fmi.myfitnesspal.food.mealpool;

import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealId;

/**
 * Defines the contract for a container that manages meals.
 */
public interface MealPool {

    void addMeal(Meal toAdd);

    Meal getMeal(MealId targetId);

    java.util.Collection<Meal> getAllMeals();
}

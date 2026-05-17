package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;

import java.util.Collection;

/**
 * Defines the contract for a container that manages meals.
 */
public interface MealPool {

    /**
     * Adds a new meal to the pool.
     *
     * @param toAdd the {@link Meal} to be added to the pool.
     * @throws IllegalArgumentException if the meal is null or if a meal
     * with the same ID already exists in the pool.
     */
    void addMeal(Meal toAdd);

    /**
     * Retrieves a specific meal from the pool based on its unique identifier.
     *
     * @param targetId the {@link MealId} of the meal to retrieve.
     * @return the requested {@link Meal}.
     * @throws IllegalArgumentException if no meal with the specified ID exists in the pool.
     */
    Meal getMeal(MealId targetId);

    /**
     * Retrieves all stored meals.
     * The returned collection should typically be unmodifiable to protect
     * the internal state of the pool from external modifications.
     *
     * @return a {@link Collection} containing all available {@link Meal} objects.
     */
    Collection<Meal> getAllMeals();

    /**
     * Clears all meals saved in the pool
     */
    void clear();
}

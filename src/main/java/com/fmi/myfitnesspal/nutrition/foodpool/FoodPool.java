package com.fmi.myfitnesspal.nutrition.foodpool;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;

import java.util.Collection;

/**
 * Defines the contract for a container that manages foods.
 */
public interface FoodPool {

    /**
     * Adds a new food to the pool.
     *
     * @param toAdd the {@link Food} to be added to the pool.
     * @throws IllegalArgumentException if the food is null or if food
     * with the same ID already exists in the pool.
     */
    void addFood(Food toAdd);

    /**
     * Retrieves a specific food from the pool based on its unique identifier.
     *
     * @param targetId the {@link FoodId} of the recipe to retrieve.
     * @return the requested {@link Food}.
     * @throws IllegalArgumentException if no food with the specified ID exists in the pool.
     */
    Food getFood(FoodId targetId);

    /**
     * Retrieves all stored foods.
     * The returned collection should typically be unmodifiable to protect
     * the internal state of the pool from external modifications.
     *
     * @return a {@link Collection} containing all available {@link Food} objects.
     */
    Collection<Food> getAllFoods();

    /**
     * Clears all foods saved in the pool
     */
    void clear();
}

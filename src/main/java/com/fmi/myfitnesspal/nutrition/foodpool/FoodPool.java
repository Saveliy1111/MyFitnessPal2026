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
     * @param foodToAdd the food object to add
     * @throws IllegalArgumentException if the food already exists
     */
    void addFood(Food foodToAdd);

    /**
     * Retrieves a specific food by its ID.
     *
     * @param targetId the ID of the food to retrieve
     * @return the requested Food object
     * @throws IllegalArgumentException if the food does not exist
     */
    Food getFood(FoodId targetId);

    /**
     * Retrieves all foods currently stored in the pool.
     *
     * @return a collection of all Food objects
     */
    Collection<Food> getAllFoods();
}

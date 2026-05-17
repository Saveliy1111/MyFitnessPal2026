package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;

import java.util.Collection;

/**
 * Defines the contract for a container that manages recipes.
 */
public interface RecipePool {

    /**
     * Adds a new recipe to the pool.
     *
     * @param toAdd the {@link Recipe} to be added to the pool.
     * @throws IllegalArgumentException if the recipe is null or if a recipe
     * with the same ID already exists in the pool.
     */
    void addRecipe(Recipe toAdd);

    /**
     * Retrieves a specific recipe from the pool based on its unique identifier.
     *
     * @param targetId the {@link RecipeId} of the recipe to retrieve.
     * @return the requested {@link Recipe}.
     * @throws IllegalArgumentException if no recipe with the specified ID exists in the pool.
     */
    Recipe getRecipe(RecipeId targetId);

    /**
     * Retrieves all stored recipes.
     * The returned collection should typically be unmodifiable to protect
     * the internal state of the pool from external modifications.
     *
     * @return a {@link Collection} containing all available {@link Recipe} objects.
     */
    Collection<Recipe> getAllRecipes();

    /**
     * Clears all recipes saved in the pool
     */
    void clear();
}

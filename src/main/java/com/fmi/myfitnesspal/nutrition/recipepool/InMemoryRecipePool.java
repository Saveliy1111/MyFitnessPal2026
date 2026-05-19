package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryRecipePool implements RecipePool, ClearableContainer {

    private final Map<RecipeId, Recipe> recipes;

    public InMemoryRecipePool() {
        this.recipes = new HashMap<>();
    }

    @Override
    public void addRecipe(Recipe recipeToAdd) {
        if (contains(recipeToAdd.getId())) {
            throw new IllegalArgumentException(GlobalConstants.ALREADY_ADDED_RECIPE_MESSAGE);
        }
        this.recipes.put(recipeToAdd.getId(), recipeToAdd);
    }

    @Override
    public Recipe getRecipe(RecipeId targetId) {
        if (!contains(targetId)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_RECIPE_MESSAGE);
        }
        return this.recipes.get(targetId);
    }

    @Override
    public Collection<Recipe> getAllRecipes() {
        return this.recipes.values();
    }

    @Override
    public void clear() {
        this.recipes.clear();
    }

    private boolean contains(RecipeId recipeId) {
        return this.recipes.containsKey(recipeId);
    }
}

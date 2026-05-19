package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.util.Collection;

public final class ProxyRecipePool implements RecipePool, ClearableContainer {

    private final UserBoundResource<RecipePool> recipePoolManager;

    public ProxyRecipePool(UserBoundResource<RecipePool> recipePoolManager) {
        this.recipePoolManager = recipePoolManager;
    }

    @Override
    public void addRecipe(Recipe recipeToAdd) {
        recipePoolManager.getActiveResource().addRecipe(recipeToAdd);
    }

    @Override
    public Recipe getRecipe(RecipeId targetId) {
        return recipePoolManager.getActiveResource().getRecipe(targetId);
    }

    @Override
    public Collection<Recipe> getAllRecipes() {
        return recipePoolManager.getActiveResource().getAllRecipes();
    }

    @Override
    public void clear() {
        RecipePool currentRecipePool = this.recipePoolManager.getActiveResource();
        if (currentRecipePool instanceof ClearableContainer clearablePool) {
            clearablePool.clear();
        }
    }
}

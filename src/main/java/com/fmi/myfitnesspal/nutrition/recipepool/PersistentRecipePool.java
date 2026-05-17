package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.storage.DataStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

public final class PersistentRecipePool implements RecipePool {

    private final RecipePool memoryRecipePool;
    private final DataStorage<RecipePool> recipeStorage;
    private final Path filePath;

    public PersistentRecipePool(RecipePool memoryRecipePool, DataStorage<RecipePool> recipeStorage, Path filePath) {
        this.memoryRecipePool = memoryRecipePool;
        this.recipeStorage = recipeStorage;
        this.filePath = filePath;

        loadFromFile();
    }

    @Override
    public void addRecipe(Recipe toAdd) {
        memoryRecipePool.addRecipe(toAdd);

        saveToFile();
    }

    @Override
    public Recipe getRecipe(RecipeId targetId) {
        return memoryRecipePool.getRecipe(targetId);
    }

    @Override
    public Collection<Recipe> getAllRecipes() {
        return memoryRecipePool.getAllRecipes();
    }

    @Override
    public void clear() {
        this.memoryRecipePool.clear();

        saveToFile();
    }

    private void saveToFile() {
        try {
            recipeStorage.save(this.memoryRecipePool, filePath);
        } catch (IOException e) {
            System.err.println("Error during automatic save of recipes: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.recipeStorage.load(this.memoryRecipePool, this.filePath);
        } catch (IOException e) {
            System.err.println("Note: Could not load initial recipe pool. Reason: " + e.getMessage());
        }
    }
}

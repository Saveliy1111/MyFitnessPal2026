package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class InMemoryRecipePoolTest {

    private RecipePool recipePool;
    private Recipe firstRecipe;
    private Recipe secondRecipe;

    @BeforeEach
    public void setUp() {
        recipePool = new InMemoryRecipePool();
        firstRecipe = new Recipe(new RecipeId("Pancakes"), 4.0);
        secondRecipe = new Recipe(new RecipeId("Omelette"), 2.0);
    }

    @Test
    public void testAddRecipeAndGetRecipe() {
        recipePool.addRecipe(firstRecipe);

        Recipe retrievedRecipe = recipePool.getRecipe(firstRecipe.getId());

        assertEquals(firstRecipe.getId(), retrievedRecipe.getId());
        assertEquals(firstRecipe.getTotalServings(), retrievedRecipe.getTotalServings());
    }

    @Test
    public void testAddRecipeThrowsExceptionWhenRecipeAlreadyExists() {
        recipePool.addRecipe(firstRecipe);

        assertThrows(IllegalArgumentException.class, () -> recipePool.addRecipe(firstRecipe));
    }

    @Test
    public void testGetRecipeThrowsExceptionWhenRecipeDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> recipePool.getRecipe(secondRecipe.getId()));
    }

    @Test
    public void testGetAllRecipes() {
        recipePool.addRecipe(firstRecipe);
        recipePool.addRecipe(secondRecipe);

        Collection<Recipe> allRecipes = recipePool.getAllRecipes();

        assertEquals(2, allRecipes.size());
        assertTrue(allRecipes.contains(firstRecipe));
        assertTrue(allRecipes.contains(secondRecipe));
    }
}

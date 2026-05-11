package com.fmi.myfitnesspal.nutrition.recipe;
import com.fmi.myfitnesspal.nutrition.food.Food;

/**
 * Utility class for calculating specific consumed portions of a given Recipe.
 * It scales down (or up) the recipe's ingredients based on the servings eaten.
 */
public final class RecipePortionCalculator {

    private RecipePortionCalculator() {
    }

    public static Recipe calculatePortion(Recipe originalRecipe, double consumedServings) {
        if (originalRecipe == null) {
            throw new IllegalArgumentException("Original recipe cannot be null.");
        }
        if (consumedServings <= 0) {
            throw new IllegalArgumentException("Consumed servings must be greater than zero.");
        }

        double ratio = consumedServings / originalRecipe.getTotalServings();
        Recipe portionedRecipe = new Recipe(originalRecipe.getId(), consumedServings);

        for (Food ingredient : originalRecipe.getIngredients()) {
            portionedRecipe.addIngredient(ingredient, ratio);
        }

        return portionedRecipe;
    }
}

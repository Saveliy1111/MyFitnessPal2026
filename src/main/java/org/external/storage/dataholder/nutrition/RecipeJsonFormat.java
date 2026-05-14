package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;

import java.util.ArrayList;
import java.util.List;

public record RecipeJsonFormat(
        String name,
        double totalServings,
        List<FoodJsonFormat> ingredients
) {

    public Recipe toDomain() {
        RecipeId recipeId = new RecipeId(this.name);
        Recipe recipe = new Recipe(recipeId, this.totalServings);

        for (FoodJsonFormat jsonIngredient : this.ingredients) {
            Food food = jsonIngredient.toDomain();
            recipe.addIngredient(food, 1.0);
        }

        return recipe;
    }

    public static RecipeJsonFormat toJson(Recipe recipe) {
        List<FoodJsonFormat> jsonIngredients = new ArrayList<>();

        for (Food food : recipe.getIngredients()) {
            jsonIngredients.add(FoodJsonFormat.toJson(food));
        }

        return new RecipeJsonFormat(
                recipe.getId().name(),
                recipe.getTotalServings(),
                jsonIngredients
        );
    }
}

package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;

import java.util.ArrayList;
import java.util.List;

public record RecipePoolJsonFormat(
        List<RecipeJsonFormat> recipes
) {
    public static RecipePoolJsonFormat toJson(RecipePool recipePool) {
        List<RecipeJsonFormat> jsonCreatedRecipes = new ArrayList<>();

        for (Recipe recipe : recipePool.getAllRecipes()) {
            jsonCreatedRecipes.add(RecipeJsonFormat.toJson(recipe));
        }

        return new RecipePoolJsonFormat(jsonCreatedRecipes);
    }

    public List<Recipe> toDomain() {
        List<Recipe> domainCreatedRecipes = new ArrayList<>();

        if (this.recipes != null) {
            for (RecipeJsonFormat jsonRecipe : this.recipes) {
                domainCreatedRecipes.add(jsonRecipe.toDomain());
            }
        }

        return domainCreatedRecipes;
    }
}

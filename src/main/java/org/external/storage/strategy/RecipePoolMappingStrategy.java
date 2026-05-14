package org.external.storage.strategy;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import org.external.storage.dataholder.nutrition.RecipePoolJsonFormat;

public final class RecipePoolMappingStrategy implements StorageMappingStrategy<RecipePool, RecipePoolJsonFormat> {

    @Override
    public RecipePoolJsonFormat extractJsonData(RecipePool recipePool) {
        return RecipePoolJsonFormat.toJson(recipePool);
    }

    @Override
    public void fillDomain(RecipePool recipePool, RecipePoolJsonFormat jsonRecipePoolData) {
        if (jsonRecipePoolData == null) {
            return;
        }

        for (Recipe recipe : jsonRecipePoolData.toDomain()) {
            recipePool.addRecipe(recipe);
        }
    }
}

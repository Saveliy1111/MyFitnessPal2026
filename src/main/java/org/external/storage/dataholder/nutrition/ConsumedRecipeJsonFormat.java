package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;

import java.time.LocalDate;

public record ConsumedRecipeJsonFormat(
        String date,
        String eatingTime,
        RecipeJsonFormat recipe
) {
    public static ConsumedRecipeJsonFormat toJson(RecipeEntry recipeEntry) {
        return new ConsumedRecipeJsonFormat(
                recipeEntry.loggedDate().toString(),
                recipeEntry.eatingTime().toString(),
                RecipeJsonFormat.toJson(recipeEntry.recipe())
        );
    }

    public RecipeEntry toDomain() {
        LocalDate parsedDate = LocalDate.parse(this.date);
        EatingTime parsedEatingTime = EatingTime.valueOf(this.eatingTime);
        Recipe recipeInDomainFormat = this.recipe.toDomain();

        return new RecipeEntry(parsedDate, parsedEatingTime, recipeInDomainFormat);
    }
}

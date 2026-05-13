package org.external.storage.strategy;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.food.FoodEntry;
import com.fmi.myfitnesspal.nutrition.meal.MealEntry;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;
import org.external.storage.dataholder.nutrition.FoodDiaryJsonFormat;

public final class FoodDiaryMappingStrategy
        implements StorageMappingStrategy<FoodDiary, FoodDiaryJsonFormat> {

    @Override
    public FoodDiaryJsonFormat extractJsonData(FoodDiary foodDiary) {
        return FoodDiaryJsonFormat.toJson(foodDiary);
    }

    @Override
    public void fillDomain(FoodDiary foodDiary, FoodDiaryJsonFormat jsonData) {
        if (jsonData == null) {
            return;
        }

        for (FoodEntry foodEntry : jsonData.toDomainFoods()) {
            foodDiary.addNutritionElement(foodEntry.loggedDate(), foodEntry.eatingTime(), foodEntry.food(), 1.0);
        }

        for (MealEntry mealEntry : jsonData.toDomainMeals()) {
            foodDiary.addNutritionElement(mealEntry.loggedDate(), mealEntry.eatingTime(), mealEntry.meal(), 1.0);
        }

        for (RecipeEntry recipeEntry : jsonData.toDomainRecipes()) {
            foodDiary.addNutritionElement(recipeEntry.loggedDate(), recipeEntry.eatingTime(),
                    recipeEntry.recipe(), 1.0);
        }
    }
}

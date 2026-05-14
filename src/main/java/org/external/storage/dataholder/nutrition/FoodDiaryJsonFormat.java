package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.food.FoodEntry;
import com.fmi.myfitnesspal.nutrition.meal.MealEntry;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeEntry;

import java.util.ArrayList;
import java.util.List;

public record FoodDiaryJsonFormat(
        List<ConsumedFoodJsonFormat> foods,
        List<ConsumedMealJsonFormat> meals,
        List<ConsumedRecipeJsonFormat> recipes
) {
    public static FoodDiaryJsonFormat toJson(FoodDiary foodDiary) {
        List<ConsumedFoodJsonFormat> jsonLoggedFoods = new ArrayList<>();
        List<ConsumedMealJsonFormat> jsonLoggedMeals = new ArrayList<>();
        List<ConsumedRecipeJsonFormat> jsonLoggedRecipes = new ArrayList<>();

        for (FoodEntry foodEntry : foodDiary.getAllConsumedFoods()) {
            jsonLoggedFoods.add(ConsumedFoodJsonFormat.toJson(foodEntry));
        }

        for (MealEntry mealEntry : foodDiary.getAllConsumedMeals()) {
            jsonLoggedMeals.add(ConsumedMealJsonFormat.toJson(mealEntry));
        }

        for (RecipeEntry recipeEntry : foodDiary.getAllConsumedRecipes()) {
            jsonLoggedRecipes.add(ConsumedRecipeJsonFormat.toJson(recipeEntry));
        }

        return new FoodDiaryJsonFormat(jsonLoggedFoods, jsonLoggedMeals, jsonLoggedRecipes);
    }

    public List<FoodEntry> toDomainFoods() {
        List<FoodEntry> domainLoggedFoods = new ArrayList<>();

        if (this.foods != null) {
            for (ConsumedFoodJsonFormat jsonFood : this.foods) {
                domainLoggedFoods.add(jsonFood.toDomain());
            }
        }
        return domainLoggedFoods;
    }

    public List<MealEntry> toDomainMeals() {
        List<MealEntry> domainLoggedMeals = new ArrayList<>();

        if (this.meals != null) {
            for (ConsumedMealJsonFormat jsonMeal : this.meals) {
                domainLoggedMeals.add(jsonMeal.toDomain());
            }
        }
        return domainLoggedMeals;
    }

    public List<RecipeEntry> toDomainRecipes() {
        List<RecipeEntry> domainLoggedRecipes = new ArrayList<>();

        if (this.recipes != null) {
            for (ConsumedRecipeJsonFormat jsonRecipe : this.recipes) {
                domainLoggedRecipes.add(jsonRecipe.toDomain());
            }
        }
        return domainLoggedRecipes;
    }
}

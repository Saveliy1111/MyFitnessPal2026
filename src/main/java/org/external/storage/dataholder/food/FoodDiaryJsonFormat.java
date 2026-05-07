package org.external.storage.dataholder.food;

import com.fmi.myfitnesspal.food.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.MealEntry;

import java.util.ArrayList;
import java.util.List;

public record FoodDiaryJsonFormat(
        List<ConsumedFoodJsonFormat> foods,
        List<ConsumedMealJsonFormat> meals
) {
    public static FoodDiaryJsonFormat toJson(FoodDiary foodDiary) {
        List<ConsumedFoodJsonFormat> jsonLoggedFoods = new ArrayList<>();
        List<ConsumedMealJsonFormat> jsonLoggedMeals = new ArrayList<>();

        for (FoodEntry foodEntry : foodDiary.getAllConsumedFoods()) {
            jsonLoggedFoods.add(ConsumedFoodJsonFormat.toJson(foodEntry));
        }

        for (MealEntry mealEntry : foodDiary.getAllConsumedMeals()) {
            jsonLoggedMeals.add(ConsumedMealJsonFormat.toJson(mealEntry));
        }

        return new FoodDiaryJsonFormat(jsonLoggedFoods, jsonLoggedMeals);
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
}

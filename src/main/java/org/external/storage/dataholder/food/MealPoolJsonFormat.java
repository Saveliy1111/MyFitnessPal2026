package org.external.storage.dataholder.food;

import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.mealpool.MealPool;

import java.util.ArrayList;
import java.util.List;

public record MealPoolJsonFormat(
        List<MealJsonFormat> meals
) {
    public static MealPoolJsonFormat toJson(MealPool mealPool) {
        List<MealJsonFormat> jsonCreatedMeals = new ArrayList<>();

        for (Meal meal : mealPool.getAllMeals()) {
            jsonCreatedMeals.add(MealJsonFormat.toJson(meal));
        }

        return new MealPoolJsonFormat(jsonCreatedMeals);
    }

    public List<Meal> toDomain() {
        List<Meal> domainCreatedMeals = new ArrayList<>();

        if (this.meals != null) {
            for (MealJsonFormat meal: this.meals) {
                domainCreatedMeals.add(meal.toDomain());
            }
        }

        return domainCreatedMeals;
    }
}

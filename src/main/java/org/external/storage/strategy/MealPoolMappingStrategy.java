package org.external.storage.strategy;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import org.external.storage.dataholder.nutrition.MealPoolJsonFormat;

public final class MealPoolMappingStrategy implements StorageMappingStrategy<MealPool, MealPoolJsonFormat> {

    @Override
    public MealPoolJsonFormat extractJsonData(MealPool mealPool) {
        return MealPoolJsonFormat.toJson(mealPool);
    }

    @Override
    public void fillDomain(MealPool mealPool, MealPoolJsonFormat jsonMealPoolData) {
        if (jsonMealPoolData == null) {
            return;
        }

        for (Meal meal : jsonMealPoolData.toDomain()) {
            mealPool.addMeal(meal);
        }
    }
}

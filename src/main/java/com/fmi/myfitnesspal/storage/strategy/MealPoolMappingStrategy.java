package com.fmi.myfitnesspal.storage.strategy;

import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.mealpool.MealPool;
import org.external.storage.dataholder.MealJsonFormat;

import java.util.ArrayList;
import java.util.List;

public final class MealPoolMappingStrategy implements StorageMappingStrategy<MealPool, MealJsonFormat> {

    @Override
    public List<MealJsonFormat> extractJsonData(MealPool mealPool) {
        List<MealJsonFormat> jsonMealData = new ArrayList<>();

        for (Meal meal : mealPool.getAllMeals()) {
            jsonMealData.add(MealJsonFormat.toJson(meal));
        }

        return jsonMealData;
    }

    @Override
    public void fillDomain(MealPool mealPool, List<MealJsonFormat> jsonMealData) {
        if (jsonMealData == null) {
            return;
        }

        for (MealJsonFormat mealInJsonFormat : jsonMealData) {
            mealPool.addMeal(mealInJsonFormat.toDomain());
        }
    }
}

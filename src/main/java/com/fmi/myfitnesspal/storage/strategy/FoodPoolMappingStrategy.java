package com.fmi.myfitnesspal.storage.strategy;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.foodpool.FoodPool;
import org.external.storage.dataholder.FoodJsonFormat;

import java.util.ArrayList;
import java.util.List;

public final class FoodPoolMappingStrategy implements StorageMappingStrategy<FoodPool, FoodJsonFormat> {

    @Override
    public List<FoodJsonFormat> extractJsonData(FoodPool foodPool) {
        List<FoodJsonFormat> jsonFoodData = new ArrayList<>();

        for (Food food : foodPool.getAllFoods()) {
            jsonFoodData.add(FoodJsonFormat.toJson(food));
        }

        return jsonFoodData;
    }

    @Override
    public void fillDomain(FoodPool foodPool, List<FoodJsonFormat> jsonFoodData) {
        if (jsonFoodData == null) {
            return;
        }

        for (FoodJsonFormat foodInJsonFormat : jsonFoodData) {
            foodPool.addFood(foodInJsonFormat.toDomain());
        }
    }
}

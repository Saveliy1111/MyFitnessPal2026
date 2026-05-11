package org.external.storage.strategy;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import org.external.storage.dataholder.nutrition.FoodPoolJsonFormat;


public final class FoodPoolMappingStrategy implements StorageMappingStrategy<FoodPool, FoodPoolJsonFormat> {

    @Override
    public FoodPoolJsonFormat extractJsonData(FoodPool foodPool) {
        return FoodPoolJsonFormat.toJson(foodPool);
    }

    @Override
    public void fillDomain(FoodPool foodPool, FoodPoolJsonFormat jsonFoodPoolData) {
        if (jsonFoodPoolData == null) {
            return;
        }

        for (Food food : jsonFoodPoolData.toDomain()) {
            foodPool.addFood(food);
        }
    }
}

package org.external.storage.dataholder.food;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.foodpool.FoodPool;

import java.util.ArrayList;
import java.util.List;

public record FoodPoolJsonFormat(
        List<FoodJsonFormat> foods
) {
    public static FoodPoolJsonFormat toJson(FoodPool foodPool) {
        List<FoodJsonFormat> jsonCreatedFoods = new ArrayList<>();

        for (Food food : foodPool.getAllFoods()) {
            jsonCreatedFoods.add(FoodJsonFormat.toJson(food));
        }

        return new FoodPoolJsonFormat(jsonCreatedFoods);
    }

    public List<Food> toDomain() {
        List<Food> domainCreatedFoods = new ArrayList<>();

        if (this.foods != null) {
            for (FoodJsonFormat jsonFood : this.foods) {
                domainCreatedFoods.add(jsonFood.toDomain());
            }
        }

        return domainCreatedFoods;
    }
}

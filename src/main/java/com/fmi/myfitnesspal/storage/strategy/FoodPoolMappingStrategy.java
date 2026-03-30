package com.fmi.myfitnesspal.storage.strategy;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.FoodPool;
import com.fmi.myfitnesspal.storage.dataholders.FoodJsonFormat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FoodPoolMappingStrategy implements StorageMappingStrategy<FoodPool, FoodJsonFormat> {

    @Override
    public List<FoodJsonFormat> extractJsonData(FoodPool foodPool) {
        List<FoodJsonFormat> jsonFoodData = new ArrayList<>();

        for (Food food : foodPool.getAllFoods()) {
            jsonFoodData.add(transformIntoJsonFormat(food));
        }

        return jsonFoodData;
    }

    @Override
    public void fillDomain(FoodPool foodPool, List<FoodJsonFormat> jsonFoodData) {
        for (FoodJsonFormat foodInJsonFormat : jsonFoodData) {
            foodPool.addFood(transformIntoDomainFormat(foodInJsonFormat));
        }
    }

    private FoodJsonFormat transformIntoJsonFormat(Food food) {
        return new FoodJsonFormat(
                food.getId().brand(),
                food.getId().description(),
                food.getServingSize(),
                food.getCalories(),
                food.getCarbs().orElse(null),
                food.getFats().orElse(null),
                food.getProtein().orElse(null)
        );
    }

    private Food transformIntoDomainFormat(FoodJsonFormat foodInJsonFormat) {
        FoodId id = new FoodId(foodInJsonFormat.brand(), foodInJsonFormat.description());
        Food.FoodBuilder builder = Food.builder(id, foodInJsonFormat.servingSize(), foodInJsonFormat.calories());

        if (foodInJsonFormat.carbs() != null) {
            builder.setCarbs(Optional.of(foodInJsonFormat.carbs()));
        }
        if (foodInJsonFormat.fats() != null) {
            builder.setFats(Optional.of(foodInJsonFormat.fats()));
        }
        if (foodInJsonFormat.protein() != null) {
            builder.setProtein(Optional.of(foodInJsonFormat.protein()));
        }

        return builder.build();
    }
}

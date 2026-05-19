package com.fmi.myfitnesspal.nutrition.foodpool;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryFoodPool implements FoodPool, ClearableContainer {

    private final Map<FoodId, Food> foods;

    public InMemoryFoodPool() {
        this.foods = new HashMap<>();
    }

    @Override
    public void addFood(Food foodToAdd) {
        if (contains(foodToAdd.getId())) {
            throw new IllegalArgumentException(GlobalConstants.ALREADY_ADDED_FOOD_MESSAGE);
        }

        this.foods.put(foodToAdd.getId(), foodToAdd);
    }

    @Override
    public Food getFood(FoodId targetId) {
        if (!contains(targetId)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_FOOD_MESSAGE);
        }

        return this.foods.get(targetId);
    }

    @Override
    public Collection<Food> getAllFoods() {
        return this.foods.values();
    }

    @Override
    public void clear() {
        this.foods.clear();
    }

    private boolean contains(FoodId foodId) {
        return this.foods.containsKey(foodId);
    }
}

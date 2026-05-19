package com.fmi.myfitnesspal.nutrition.foodpool;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.util.Collection;

public final class ProxyFoodPool implements FoodPool, ClearableContainer {
    private final UserBoundResource<FoodPool> foodPoolManager;

    public ProxyFoodPool(UserBoundResource<FoodPool> foodPoolManager) {
        this.foodPoolManager = foodPoolManager;
    }

    @Override
    public void addFood(Food foodToAdd) {
        foodPoolManager.getActiveResource().addFood(foodToAdd);
    }

    @Override
    public Food getFood(FoodId targetId) {
        return foodPoolManager.getActiveResource().getFood(targetId);
    }

    @Override
    public Collection<Food> getAllFoods() {
        return foodPoolManager.getActiveResource().getAllFoods();
    }

    @Override
    public void clear() {
        FoodPool currentFoodPool = this.foodPoolManager.getActiveResource();
        if (currentFoodPool instanceof ClearableContainer clearablePool) {
            clearablePool.clear();
        }
    }
}

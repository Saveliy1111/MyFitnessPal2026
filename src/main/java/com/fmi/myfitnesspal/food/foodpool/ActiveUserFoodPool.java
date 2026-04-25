package com.fmi.myfitnesspal.food.foodpool;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;

import java.util.Collection;

public final class ActiveUserFoodPool implements FoodPool {
    private UserResourceContainerManager<FoodPool> foodPoolManager;

    public ActiveUserFoodPool(UserResourceContainerManager<FoodPool> foodPoolManager) {
        this.foodPoolManager = foodPoolManager;
    }

    @Override
    public void addFood(Food foodToAdd) {
        foodPoolManager.getActiveResourceContainer().addFood(foodToAdd);
    }

    @Override
    public Food getFood(FoodId targetId) {
        return foodPoolManager.getActiveResourceContainer().getFood(targetId);
    }

    @Override
    public Collection<Food> getAllFoods() {
        return foodPoolManager.getActiveResourceContainer().getAllFoods();
    }
}

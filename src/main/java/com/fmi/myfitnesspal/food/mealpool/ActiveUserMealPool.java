package com.fmi.myfitnesspal.food.mealpool;

import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealId;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;

import java.util.Collection;

public final class ActiveUserMealPool implements MealPool {
    private UserResourceContainerManager<MealPool> mealPoolManager;

    public ActiveUserMealPool(UserResourceContainerManager<MealPool> mealPoolManager) {
        this.mealPoolManager = mealPoolManager;
    }

    @Override
    public void addMeal(Meal mealToAdd) {
        mealPoolManager.getActiveResourceContainer().addMeal(mealToAdd);
    }

    @Override
    public Meal getMeal(MealId targetId) {
        return mealPoolManager.getActiveResourceContainer().getMeal(targetId);
    }

    @Override
    public Collection<Meal> getAllMeals() {
        return mealPoolManager.getActiveResourceContainer().getAllMeals();
    }
}

package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.util.Collection;

public final class ProxyMealPool implements MealPool, ClearableContainer {
    private final UserBoundResource<MealPool> mealPoolManager;

    public ProxyMealPool(UserBoundResource<MealPool> mealPoolManager) {
        this.mealPoolManager = mealPoolManager;
    }

    @Override
    public void addMeal(Meal mealToAdd) {
        mealPoolManager.getActiveResource().addMeal(mealToAdd);
    }

    @Override
    public Meal getMeal(MealId targetId) {
        return mealPoolManager.getActiveResource().getMeal(targetId);
    }

    @Override
    public Collection<Meal> getAllMeals() {
        return mealPoolManager.getActiveResource().getAllMeals();
    }

    @Override
    public void clear() {
        MealPool currentMealPool = this.mealPoolManager.getActiveResource();
        if (currentMealPool instanceof ClearableContainer clearablePool) {
            clearablePool.clear();
        }
    }
}

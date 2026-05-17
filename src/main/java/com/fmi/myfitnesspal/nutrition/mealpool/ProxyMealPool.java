package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;

import java.util.Collection;

public final class ProxyMealPool implements MealPool {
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
        this.mealPoolManager.getActiveResource().clear();
    }
}

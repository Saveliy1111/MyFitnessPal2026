package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryMealPool implements MealPool, ClearableContainer {

    private final Map<MealId, Meal> meals;

    public InMemoryMealPool() {
        this.meals = new HashMap<>();
    }

    @Override
    public void addMeal(Meal mealToAdd) {
        if (contains(mealToAdd.getId())) {
            throw new IllegalArgumentException(GlobalConstants.ALREADY_ADDED_MEAL_MESSAGE);
        }
        this.meals.put(mealToAdd.getId(), mealToAdd);
    }

    @Override
    public Meal getMeal(MealId targetId) {
        if (!this.meals.containsKey(targetId)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_MEAL_MESSAGE);
        }

        return this.meals.get(targetId);
    }

    @Override
    public Collection<Meal> getAllMeals() {
        return this.meals.values();
    }

    @Override
    public void clear() {
        this.meals.clear();
    }

    private boolean contains(MealId mealId) {
        return this.meals.containsKey(mealId);
    }
}

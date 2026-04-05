package com.fmi.myfitnesspal.food.mealpool;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealId;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryMealPool implements MealPool {

    private final Map<MealId, Meal> meals;

    public InMemoryMealPool() {
        this.meals = new HashMap<>();
    }

    public void addMeal(Meal toAdd) {
        this.meals.put(toAdd.getId(), toAdd);
    }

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
}

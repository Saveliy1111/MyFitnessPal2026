package com.fmi.myfitnesspal.nutrition.mealpool;

import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.storage.DataStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

public final class PersistentMealPool implements MealPool {
    private final MealPool memoryMealPool;
    private final DataStorage<MealPool> mealStorage;
    private final Path filePath;

    public PersistentMealPool(MealPool memoryMealPool, DataStorage<MealPool> mealStorage, Path filePath) {
        this.memoryMealPool = memoryMealPool;
        this.mealStorage = mealStorage;
        this.filePath = filePath;

        loadFromFile();
    }

    @Override
    public void addMeal(Meal toAdd) {
        memoryMealPool.addMeal(toAdd);

        saveToFile();
    }

    @Override
    public Meal getMeal(MealId targetId) {
        return memoryMealPool.getMeal(targetId);
    }

    @Override
    public Collection<Meal> getAllMeals() {
        return memoryMealPool.getAllMeals();
    }

    @Override
    public void clear() {
        this.memoryMealPool.clear();

        saveToFile();
    }

    private void saveToFile() {
        try {
            mealStorage.save(this.memoryMealPool, filePath);
        } catch (IOException e) {
            System.err.println("Error during automatic save of meals: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.mealStorage.load(this.memoryMealPool, this.filePath);
        } catch (IOException e) {
            System.err.println("Note: Could not load initial meal pool. Reason: " + e.getMessage());
        }
    }
}

package com.fmi.myfitnesspal.nutrition.foodpool;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.storage.DataStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

public final class PersistentFoodPool implements FoodPool {

    private final FoodPool memoryFoodPool;
    private final DataStorage<FoodPool> createdFoodsStorage;
    private final Path filePath;

    public PersistentFoodPool(FoodPool memoryFoodPool, DataStorage<FoodPool> createdFoodsStorage, Path filePath) {
        this.memoryFoodPool = memoryFoodPool;
        this.createdFoodsStorage = createdFoodsStorage;
        this.filePath = filePath;

        loadFromFile();
    }

    @Override
    public void addFood(Food foodToAdd) {
        memoryFoodPool.addFood(foodToAdd);

        saveToFile();
    }

    @Override
    public Food getFood(FoodId targetId) {
        return memoryFoodPool.getFood(targetId);
    }

    @Override
    public Collection<Food> getAllFoods() {
        return memoryFoodPool.getAllFoods();
    }

    @Override
    public void clear() {
        this.memoryFoodPool.clear();

        saveToFile();
    }

    private void saveToFile() {
        try {
            createdFoodsStorage.save(memoryFoodPool, filePath);
        } catch (IOException exception) {
            System.err.println("Error during automatic save of foods: " + exception.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.createdFoodsStorage.load(this.memoryFoodPool, this.filePath);
        } catch (IOException e) {
            System.err.println("Note: Could not load initial food pool. Reason: " + e.getMessage());
        }
    }
}

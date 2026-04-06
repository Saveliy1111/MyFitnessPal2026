package com.fmi.myfitnesspal.food.foodpool;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.storage.DataStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

public final class PersistentFoodPool implements FoodPool {

    private final FoodPool memoryFoodPool;
    private final DataStorage<FoodPool> foodStorage;
    private final Path filePath;

    public PersistentFoodPool(FoodPool memoryFoodPool, DataStorage<FoodPool> foodStorage, Path filePath) {
        this.memoryFoodPool = memoryFoodPool;
        this.foodStorage = foodStorage;
        this.filePath = filePath;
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

    private void saveToFile() {
        try {
            foodStorage.save(memoryFoodPool, filePath);
        } catch (IOException exception) {
            System.err.println("Error during automatic save of foods: " + exception.getMessage());
        }
    }
}

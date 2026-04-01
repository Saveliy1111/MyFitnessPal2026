package com.fmi.myfitnesspal.cli;

import com.fmi.myfitnesspal.food.FoodPool;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.water.WaterDiary;

import java.io.IOException;
import java.nio.file.Path;

public final class StorageManager {
    public void loadApplicationData(boolean loadFood, boolean loadWater,
                                    DataStorage<FoodPool> foodStorage, FoodPool foodPool, Path foodPath,
                                    DataStorage<WaterDiary> waterStorage, WaterDiary waterDiary, Path waterPath) {
        try {
            if (loadFood) {
                foodStorage.load(foodPool, foodPath);
            }
            if (loadWater) {
                waterStorage.load(waterDiary, waterPath);
            }
        } catch (IOException e) {
            System.err.println("Error occurred while loading the file " + e.getMessage());
        }
    }

    public void saveApplicationData(boolean saveFood, boolean saveWater,
                                    DataStorage<FoodPool> foodStorage, FoodPool foodPool, Path foodPath,
                                    DataStorage<WaterDiary> waterStorage, WaterDiary waterDiary, Path waterPath) {
        try {
            if (saveFood) {
                foodStorage.save(foodPool, foodPath);
            }
            if (saveWater) {
                waterStorage.save(waterDiary, waterPath);
            }
        } catch (IOException e) {
            System.err.println("Error occurred while saving the file " + e.getMessage());
        }
    }
}

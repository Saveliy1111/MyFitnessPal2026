package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class PersistentWaterDiary implements WaterDiary {
    private final WaterDiary memoryWaterDiary;
    private final DataStorage<WaterDiary> waterStorage;
    private final Path filePath;

    public PersistentWaterDiary(WaterDiary memoryWaterDiary, DataStorage<WaterDiary> waterStorage, Path filePath) {
        this.memoryWaterDiary = memoryWaterDiary;
        this.waterStorage = waterStorage;
        this.filePath = filePath;

        loadFromFile();
    }

    @Override
    public void addWater(LocalDate date, Portion portion) {
        memoryWaterDiary.addWater(date, portion);

        saveToFile();
    }

    @Override
    public void addWater(LocalDate date, int quantity) {
        memoryWaterDiary.addWater(date, quantity);

        saveToFile();
    }

    @Override
    public void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException {
        memoryWaterDiary.removeWater(date, quantity);
        saveToFile();
    }

    @Override
    public void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException {
        memoryWaterDiary.removeWater(date, portion);
        saveToFile();
    }

    @Override
    public int getDailyWater(LocalDate date) {
        return memoryWaterDiary.getDailyWater(date);
    }

    @Override
    public List<WaterIntakeEntry> getAllRecords() {
        return memoryWaterDiary.getAllRecords();
    }

    @Override
    public void clear() {
        this.memoryWaterDiary.clear();

        saveToFile();
    }

    private void saveToFile() {
        try {
            waterStorage.save(memoryWaterDiary, filePath);
        } catch (IOException exception) {
            System.err.println("Error during automatic save of water diary: " + exception.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.waterStorage.load(this.memoryWaterDiary, this.filePath);
        } catch (IOException e) {
            System.err.println("Note: Could not load initial water diary. Reason: " + e.getMessage());
        }
    }
}

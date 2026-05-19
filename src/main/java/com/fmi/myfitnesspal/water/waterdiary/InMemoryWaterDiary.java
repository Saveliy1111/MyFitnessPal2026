package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.Water;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class InMemoryWaterDiary implements WaterDiary, ClearableContainer {
    private final Map<LocalDate, Water> diary;

    public InMemoryWaterDiary() {
        this(new HashMap<>());
    }

    public InMemoryWaterDiary(Map<LocalDate, Water> diary) {
        this.diary = Objects.requireNonNull(diary);
    }

    @Override
    public void addWater(LocalDate date, Portion portion) {
        diary.putIfAbsent(date, new Water());
        diary.get(date).add(portion);
    }

    @Override
    public void addWater(LocalDate date, int quantity) {
        diary.putIfAbsent(date, new Water());
        diary.get(date).add(quantity);
    }

    @Override
    public void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException {
        if (!diary.containsKey(date)) {
            throw new WaterNotLoggedException("No water intake is recorded for the given date");
        }
        diary.get(date).remove(quantity);
    }

    @Override
    public void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException {
        if (!diary.containsKey(date)) {
            throw new WaterNotLoggedException("No water intake is recorded for the given date");
        }
        diary.get(date).remove(portion);
    }

    @Override
    public int getDailyWater(LocalDate date) {
        if (!diary.containsKey(date)) {
            return 0;
        }
        return diary.get(date).getQuantity();
    }

    @Override
    public List<WaterIntakeEntry> getAllRecords() {
        List<WaterIntakeEntry> waterIntakeRecords = new ArrayList<>();
        for (Map.Entry<LocalDate, Water> entry : diary.entrySet()) {
            LocalDate dateOfEntry = entry.getKey();
            int waterQuantity = entry.getValue().getQuantity();
            waterIntakeRecords.add(new WaterIntakeEntry(dateOfEntry, waterQuantity));
        }

        return waterIntakeRecords;
    }

    @Override
    public void clear() {
        this.diary.clear();
    }
}

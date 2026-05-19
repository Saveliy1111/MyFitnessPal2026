package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.storage.sync.ClearableContainer;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.List;

public final class ProxyWaterDiary implements WaterDiary, ClearableContainer {
    private final UserBoundResource<WaterDiary> waterDiaryManager;

    public ProxyWaterDiary(UserBoundResource<WaterDiary> waterDiaryManager) {
        this.waterDiaryManager = waterDiaryManager;
    }


    @Override
    public void addWater(LocalDate date, Portion portion) {
        waterDiaryManager.getActiveResource().addWater(date, portion);
    }

    @Override
    public void addWater(LocalDate date, int quantity) {
        waterDiaryManager.getActiveResource().addWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException {
        waterDiaryManager.getActiveResource().removeWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException {
        waterDiaryManager.getActiveResource().removeWater(date, portion);
    }

    @Override
    public int getDailyWater(LocalDate date) {
        return waterDiaryManager.getActiveResource().getDailyWater(date);
    }

    @Override
    public List<WaterIntakeEntry> getAllRecords() {
        return waterDiaryManager.getActiveResource().getAllRecords();
    }

    @Override
    public void clear() {
        WaterDiary currentWaterDiary = this.waterDiaryManager.getActiveResource();
        if (currentWaterDiary instanceof ClearableContainer clearableDiary) {
            clearableDiary.clear();
        }
    }
}

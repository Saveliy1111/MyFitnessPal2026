package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.List;

public final class ActiveUserWaterDiary implements WaterDiary {
    private final UserResourceContainerManager<WaterDiary> waterDiaryManager;

    public ActiveUserWaterDiary(UserResourceContainerManager<WaterDiary> waterDiaryManager) {
        this.waterDiaryManager = waterDiaryManager;
    }


    @Override
    public void addWater(LocalDate date, Portion portion) {
        waterDiaryManager.getActiveResourceContainer().addWater(date, portion);
    }

    @Override
    public void addWater(LocalDate date, int quantity) {
        waterDiaryManager.getActiveResourceContainer().addWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException {
        waterDiaryManager.getActiveResourceContainer().removeWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException {
        waterDiaryManager.getActiveResourceContainer().removeWater(date, portion);
    }

    @Override
    public int getDailyWater(LocalDate date) {
        return waterDiaryManager.getActiveResourceContainer().getDailyWater(date);
    }

    @Override
    public List<WaterIntakeEntry> getAllRecords() {
        return waterDiaryManager.getActiveResourceContainer().getAllRecords();
    }
}

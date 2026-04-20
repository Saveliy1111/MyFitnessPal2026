package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class UserWaterDiary implements WaterDiary {
    private WaterDiary waterDiary;
    private final Function<String, WaterDiary> waterDiaryCreator;
    private Map<String, WaterDiary> userWaterDiaryHolder;

    public UserWaterDiary(WaterDiary waterDiary, String currentUserName, Function<String, WaterDiary> waterDiaryCreator) {
        this.waterDiary = waterDiary;
        this.waterDiaryCreator = waterDiaryCreator;
        this.userWaterDiaryHolder = new HashMap<>();
        this.userWaterDiaryHolder.put(currentUserName, this.waterDiary);
    }

    public void switchCurrentUser(String newUserName) {

        if (userWaterDiaryHolder.containsKey(newUserName)) {
            waterDiary = userWaterDiaryHolder.get(newUserName);
        } else {
            waterDiary = waterDiaryCreator.apply(newUserName);
            userWaterDiaryHolder.put(newUserName, waterDiary);
        }
    }

    @Override
    public void addWater(LocalDate date, Portion portion) {
        waterDiary.addWater(date, portion);
    }

    @Override
    public void addWater(LocalDate date, int quantity) {
        waterDiary.addWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, int quantity) throws WaterNotLoggedException {
        waterDiary.removeWater(date, quantity);
    }

    @Override
    public void removeWater(LocalDate date, Portion portion) throws WaterNotLoggedException {
        waterDiary.removeWater(date, portion);
    }

    @Override
    public int getDailyWater(LocalDate date) {
        return waterDiary.getDailyWater(date);
    }

    @Override
    public List<WaterIntakeEntry> getAllRecords() {
        return waterDiary.getAllRecords();
    }


}

package com.fmi.myfitnesspal.storage.strategy;

import com.fmi.myfitnesspal.storage.dataholders.WaterJsonFormat;
import com.fmi.myfitnesspal.water.Water;
import com.fmi.myfitnesspal.water.WaterDiary;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WaterDiaryMappingStrategy implements StorageMappingStrategy<WaterDiary, WaterJsonFormat> {

    @Override
    public List<WaterJsonFormat> extractJsonData(WaterDiary waterDiary) {
        List<WaterJsonFormat> jsonModels = new ArrayList<>();

        for (Map.Entry<LocalDate, Water> entry : waterDiary.getAllRecords().entrySet()) {
            LocalDate date = entry.getKey();
            int waterQuantity = entry.getValue().getQuantity();
            WaterIntakeEntry waterIntakeEntry = new WaterIntakeEntry(date, waterQuantity);

            jsonModels.add(transformIntoJsonFormat(waterIntakeEntry));
        }

        return jsonModels;
    }

    @Override
    public void fillDomain(WaterDiary waterDiary, List<WaterJsonFormat> jsonWaterData) {
        for (WaterJsonFormat waterInJsonFormat : jsonWaterData) {
            WaterIntakeEntry intake = transformIntoDomainFormat(waterInJsonFormat);
            waterDiary.addWater(intake.date(), intake.quantityInMl());
        }
    }

    private WaterJsonFormat transformIntoJsonFormat(WaterIntakeEntry waterIntakeEntry) {
        return new WaterJsonFormat(
                waterIntakeEntry.date().toString(),
                waterIntakeEntry.quantityInMl()
        );
    }

    private WaterIntakeEntry transformIntoDomainFormat(WaterJsonFormat waterInJsonFormat) {
        LocalDate date = LocalDate.parse(waterInJsonFormat.date());
        int waterQuantity = waterInJsonFormat.ml();

        return new WaterIntakeEntry(date, waterQuantity);
    }
}

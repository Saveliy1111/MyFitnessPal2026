package org.external.storage.dataholder.water;

import com.fmi.myfitnesspal.water.WaterIntakeEntry;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;

import java.util.ArrayList;
import java.util.List;

public record WaterDiaryJsonFormat(
        List<WaterJsonFormat> waterEntries
) {

    public static WaterDiaryJsonFormat toJson(WaterDiary waterDiary) {
        List<WaterJsonFormat> jsonWaterEntries = new ArrayList<>();

        for (WaterIntakeEntry waterEntry : waterDiary.getAllRecords()) {
            jsonWaterEntries.add(WaterJsonFormat.toJson(waterEntry));
        }

        return new WaterDiaryJsonFormat(jsonWaterEntries);
    }

    public List<WaterIntakeEntry> toDomain() {
        List<WaterIntakeEntry> domainWaterEntries = new ArrayList<>();

        if (this.waterEntries != null) {
            for (WaterJsonFormat jsonWater : this.waterEntries) {
                domainWaterEntries.add(jsonWater.toDomain());
            }
        }

        return domainWaterEntries;
    }
}

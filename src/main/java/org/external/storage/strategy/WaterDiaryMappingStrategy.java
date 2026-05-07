package org.external.storage.strategy;

import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.storage.dataholder.water.WaterDiaryJsonFormat;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

public final class WaterDiaryMappingStrategy implements StorageMappingStrategy<WaterDiary, WaterDiaryJsonFormat> {

    @Override
    public WaterDiaryJsonFormat extractJsonData(WaterDiary waterDiary) {
        return WaterDiaryJsonFormat.toJson(waterDiary);
    }

    @Override
    public void fillDomain(WaterDiary waterDiary, WaterDiaryJsonFormat jsonWaterDiaryData) {
        if (jsonWaterDiaryData == null) {
            return;
        }

        for (WaterIntakeEntry waterIntake: jsonWaterDiaryData.toDomain()) {
            waterDiary.addWater(waterIntake.date(), waterIntake.quantityInMl());
        }

    }

}

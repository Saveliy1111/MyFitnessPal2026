package org.external.storage.strategy;

import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.storage.dataholder.WaterJsonFormat;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;

import java.util.ArrayList;
import java.util.List;

public final class WaterDiaryMappingStrategy implements StorageMappingStrategy<WaterDiary, WaterJsonFormat> {

    @Override
    public List<WaterJsonFormat> extractJsonData(WaterDiary waterDiary) {
        List<WaterJsonFormat> jsonModels = new ArrayList<>();

        for (WaterIntakeEntry entry : waterDiary.getAllRecords()) {
            jsonModels.add(WaterJsonFormat.toJson(entry));
        }

        return jsonModels;
    }

    @Override
    public void fillDomain(WaterDiary waterDiary, List<WaterJsonFormat> jsonWaterData) {
        if (jsonWaterData == null) {
            return;
        }

        for (WaterJsonFormat waterInJsonFormat : jsonWaterData) {
            WaterIntakeEntry intake = waterInJsonFormat.toDomain();
            waterDiary.addWater(intake.date(), intake.quantityInMl());
        }
    }

}

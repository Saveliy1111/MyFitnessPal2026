package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.water.WaterIntakeEntry;
import com.fmi.myfitnesspal.water.waterdiary.InMemoryWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.storage.dataholder.water.WaterDiaryJsonFormat;
import org.external.storage.dataholder.water.WaterJsonFormat;
import org.external.storage.strategy.WaterDiaryMappingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WaterDiaryMappingStrategyTest {

    private WaterDiaryMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new WaterDiaryMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        WaterDiary diary = new InMemoryWaterDiary();
        LocalDate testDate = LocalDate.of(2023, 10, 25);
        diary.addWater(testDate, 1500);

        WaterDiaryJsonFormat resultJsonData = strategy.extractJsonData(diary);

        assertEquals(1, resultJsonData.waterEntries().size());

        WaterJsonFormat mappedWater = resultJsonData.waterEntries().get(0);
        assertEquals("2023-10-25", mappedWater.date());
        assertEquals(1500, mappedWater.ml());
    }

    @Test
    void testFillDomain() {
        WaterDiary emptyDiary = new InMemoryWaterDiary();
        WaterJsonFormat jsonWater = new WaterJsonFormat("2023-10-26", 2000);
        WaterDiaryJsonFormat waterDiaryJsonData = new WaterDiaryJsonFormat(List.of(jsonWater));

        strategy.fillDomain(emptyDiary, waterDiaryJsonData);

        List<WaterIntakeEntry> waterIntakeRecords = emptyDiary.getAllRecords();
        assertEquals(1, waterIntakeRecords.size());

        WaterIntakeEntry entry = waterIntakeRecords.get(0);
        LocalDate expectedDate = LocalDate.of(2023, 10, 26);
        assertEquals(expectedDate, entry.date());
        assertEquals(2000, entry.quantityInMl());
    }
}

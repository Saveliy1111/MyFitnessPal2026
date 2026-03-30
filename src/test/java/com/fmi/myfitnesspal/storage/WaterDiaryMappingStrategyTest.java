package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.storage.dataholders.WaterJsonFormat;
import com.fmi.myfitnesspal.storage.strategy.WaterDiaryMappingStrategy;
import com.fmi.myfitnesspal.water.Water;
import com.fmi.myfitnesspal.water.WaterDiary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class WaterDiaryMappingStrategyTest {

    private WaterDiaryMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new WaterDiaryMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        WaterDiary diary = new WaterDiary();
        LocalDate testDate = LocalDate.of(2023, 10, 25);
        diary.addWater(testDate, 1500);

        List<WaterJsonFormat> jsonFormats = strategy.extractJsonData(diary);

        assertEquals(1, jsonFormats.size());

        WaterJsonFormat mappedWater = jsonFormats.get(0);
        assertEquals("2023-10-25", mappedWater.date());
        assertEquals(1500, mappedWater.ml());
    }

    @Test
    void testFillDomain() {
        WaterDiary emptyDiary = new WaterDiary();
        WaterJsonFormat jsonWater = new WaterJsonFormat("2023-10-26", 2000);
        List<WaterJsonFormat> jsonList = List.of(jsonWater);

        strategy.fillDomain(emptyDiary, jsonList);

        Map<LocalDate, Water> records = emptyDiary.getAllRecords();
        assertEquals(1, records.size());

        LocalDate expectedDate = LocalDate.of(2023, 10, 26);
        assertTrue(records.containsKey(expectedDate));
        assertEquals(2000, records.get(expectedDate).getQuantity());
    }
}

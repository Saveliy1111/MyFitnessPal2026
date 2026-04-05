package com.fmi.myfitnesspal.water.waterdiary;

import com.fmi.myfitnesspal.exception.WaterNotLoggedException;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.water.Portion;
import com.fmi.myfitnesspal.water.WaterIntakeEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistentWaterDiaryTest {

    @Mock
    private WaterDiary memoryWaterDiaryMock;

    @Mock
    private DataStorage<WaterDiary> waterStorageMock;

    private Path testFilePath;

    private PersistentWaterDiary persistentWaterDiary;

    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testFilePath = Path.of("dummy_water_path.json");
        testDate = LocalDate.of(2023, 10, 25); // Примерна дата за тестовете

        persistentWaterDiary = new PersistentWaterDiary(memoryWaterDiaryMock, waterStorageMock, testFilePath);
    }

    @Test
    void addWaterWithPortionShouldTriggerSave() throws IOException {
        Portion testPortion = Portion.P_500;

        persistentWaterDiary.addWater(testDate, testPortion);

        verify(memoryWaterDiaryMock, times(1)).addWater(testDate, testPortion);
        verify(waterStorageMock, times(1)).save(memoryWaterDiaryMock, testFilePath);
    }

    @Test
    void removeWaterWithQuantityShouldTriggerSave() throws IOException, WaterNotLoggedException {
        int quantityToRemove = 250;

        persistentWaterDiary.removeWater(testDate, quantityToRemove);

        verify(memoryWaterDiaryMock, times(1)).removeWater(testDate, quantityToRemove);
        verify(waterStorageMock, times(1)).save(memoryWaterDiaryMock, testFilePath);
    }

    @Test
    void addWaterWithIOExceptionShouldNotThrow() throws IOException {
        int quantityToAdd = 500;

        doThrow(new IOException("Simulated disk error"))
                .when(waterStorageMock).save(memoryWaterDiaryMock, testFilePath);

        assertDoesNotThrow(() -> persistentWaterDiary.addWater(testDate, quantityToAdd));
        verify(memoryWaterDiaryMock, times(1)).addWater(testDate, quantityToAdd);
    }

    @Test
    void getDailyWater() {
        int expectedWater = 1500;
        when(memoryWaterDiaryMock.getDailyWater(testDate)).thenReturn(expectedWater);

        int actualWater = persistentWaterDiary.getDailyWater(testDate);

        assertEquals(expectedWater, actualWater);
        verify(memoryWaterDiaryMock, times(1)).getDailyWater(testDate);
        verifyNoInteractions(waterStorageMock);
    }

    @Test
    void getAllRecords() {
        List<WaterIntakeEntry> expectedRecords = List.of(mock(WaterIntakeEntry.class));
        when(memoryWaterDiaryMock.getAllRecords()).thenReturn(expectedRecords);

        List<WaterIntakeEntry> actualRecords = persistentWaterDiary.getAllRecords();

        assertEquals(expectedRecords, actualRecords);
        verify(memoryWaterDiaryMock, times(1)).getAllRecords();
        verifyNoInteractions(waterStorageMock);
    }
}

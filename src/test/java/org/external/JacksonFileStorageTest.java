package org.external;

import com.fmi.myfitnesspal.food.foodpool.FoodPool;
import com.fmi.myfitnesspal.food.foodpool.InMemoryFoodPool;
import org.external.storage.dataholder.FoodJsonFormat;
import com.fmi.myfitnesspal.storage.strategy.StorageMappingStrategy;
import org.external.storage.JacksonFileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JacksonFileStorageTest {

    @Mock
    private StorageMappingStrategy<FoodPool, FoodJsonFormat> mockStrategy;


    private JacksonFileStorage<FoodPool, FoodJsonFormat> fileStorage;
    private Path tempFile;

    @BeforeEach
    void setUp() throws IOException {
        fileStorage = new JacksonFileStorage<>(FoodJsonFormat.class, mockStrategy);

        tempFile = Files.createTempFile("test_foods", ".json");
    }

    @Test
    void testSaveDelegatesToStrategyAndWritesToFile() throws IOException {
        FoodPool dummyPool = new InMemoryFoodPool();
        FoodJsonFormat dummyJson = new FoodJsonFormat("TestBrand", "TestDesc", 100, 100, null, null, null);

        when(mockStrategy.extractJsonData(dummyPool)).thenReturn(List.of(dummyJson));


        fileStorage.save(dummyPool, tempFile);


        verify(mockStrategy, times(1)).extractJsonData(dummyPool);
        String fileContent = Files.readString(tempFile);
        assertFalse(fileContent.isBlank(), "File should not be empty");
        assertTrue(fileContent.contains("TestBrand"), "File should contain JSON data");
    }
}

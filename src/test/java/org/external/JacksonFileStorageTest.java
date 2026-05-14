package org.external;

import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.InMemoryFoodPool;
import org.external.storage.dataholder.nutrition.FoodJsonFormat;
import org.external.storage.dataholder.nutrition.FoodPoolJsonFormat;
import org.external.storage.strategy.StorageMappingStrategy;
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
    private StorageMappingStrategy<FoodPool, FoodPoolJsonFormat> mockStrategy;


        private JacksonFileStorage<FoodPool, FoodPoolJsonFormat> fileStorage;
    private Path tempFile;

    @BeforeEach
    void setUp() throws IOException {
        fileStorage = new JacksonFileStorage<>(FoodPoolJsonFormat.class, mockStrategy);

        tempFile = Files.createTempFile("test_foods", ".json");
    }

    @Test
    void testSaveDelegatesToStrategyAndWritesToFile() throws IOException {
        FoodPool dummyPool = new InMemoryFoodPool();
        FoodJsonFormat dummyFoodJson = new FoodJsonFormat("TestBrand", "TestDesc", 100.0, 100.0, null, null, null);
        FoodPoolJsonFormat dummyPoolJson = new FoodPoolJsonFormat(List.of(dummyFoodJson));

        when(mockStrategy.extractJsonData(dummyPool)).thenReturn(dummyPoolJson);

        fileStorage.save(dummyPool, tempFile);

        verify(mockStrategy, times(1)).extractJsonData(dummyPool);
        String fileContent = Files.readString(tempFile);
        assertFalse(fileContent.isBlank(), "File should not be empty");
        assertTrue(fileContent.contains("TestBrand"), "File should contain JSON data");
    }
}

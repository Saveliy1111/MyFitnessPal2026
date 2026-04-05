package com.fmi.myfitnesspal.food.foodpool;

import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.storage.DataStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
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
class PersistentFoodPoolTest {

    @Mock
    private FoodPool memoryFoodPoolMock;

    @Mock
    private DataStorage<FoodPool> foodStorageMock;

    private Path testFilePath;

    private PersistentFoodPool persistentFoodPool;

    @BeforeEach
    void setUp() {
        testFilePath = Path.of("dummy_path.json");

        persistentFoodPool = new PersistentFoodPool(memoryFoodPoolMock, foodStorageMock, testFilePath);
    }

    @Test
    void addFoodShouldTriggerSave() throws IOException {
        Food foodMock = mock(Food.class);

        persistentFoodPool.addFood(foodMock);

        verify(memoryFoodPoolMock, times(1)).addFood(foodMock);
        verify(foodStorageMock, times(1)).save(memoryFoodPoolMock, testFilePath);
    }

    @Test
    void addFoodWithIOExceptionShouldNotThrow() throws IOException {
        Food foodMock = mock(Food.class);

        doThrow(new IOException("Simulated disk error")).when(foodStorageMock).save(memoryFoodPoolMock, testFilePath);

        assertDoesNotThrow(() -> persistentFoodPool.addFood(foodMock));
        verify(memoryFoodPoolMock, times(1)).addFood(foodMock);
    }

    @Test
    void getFood() {
        FoodId foodIdMock = mock(FoodId.class);
        Food expectedFood = mock(Food.class);

        when(memoryFoodPoolMock.getFood(foodIdMock)).thenReturn(expectedFood);

        Food actualFood = persistentFoodPool.getFood(foodIdMock);

        assertEquals(expectedFood, actualFood);
        verify(memoryFoodPoolMock, times(1)).getFood(foodIdMock);
        verifyNoInteractions(foodStorageMock);
    }

    @Test
    void getAllFoods() {
        Collection<Food> expectedFoods = List.of(mock(Food.class), mock(Food.class));
        when(memoryFoodPoolMock.getAllFoods()).thenReturn(expectedFoods);

        Collection<Food> actualFoods = persistentFoodPool.getAllFoods();

        assertEquals(expectedFoods, actualFoods);
        verify(memoryFoodPoolMock, times(1)).getAllFoods();
        verifyNoInteractions(foodStorageMock);
    }
}

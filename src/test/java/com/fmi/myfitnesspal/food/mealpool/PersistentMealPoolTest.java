package com.fmi.myfitnesspal.food.mealpool;

import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealId;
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
class PersistentMealPoolTest {

    @Mock
    private MealPool memoryMealPoolMock;

    @Mock
    private DataStorage<MealPool> mealStorageMock;

    private Path testFilePath;

    private PersistentMealPool persistentMealPool;

    @BeforeEach
    void setUp() {
        testFilePath = Path.of("dummy_meals_path.json");

        persistentMealPool = new PersistentMealPool(memoryMealPoolMock, mealStorageMock, testFilePath);
    }

    @Test
    void addMealShouldAndTriggerSave() throws IOException {
        Meal mealMock = mock(Meal.class);

        persistentMealPool.addMeal(mealMock);

        verify(memoryMealPoolMock, times(1)).addMeal(mealMock);
        verify(mealStorageMock, times(1)).save(memoryMealPoolMock, testFilePath);
    }

    @Test
    void addMealWithIOExceptionShouldNotThrow() throws IOException {
        Meal mealMock = mock(Meal.class);

        doThrow(new IOException("Simulated disk error"))
                .when(mealStorageMock).save(memoryMealPoolMock, testFilePath);


        assertDoesNotThrow(() -> persistentMealPool.addMeal(mealMock));
        verify(memoryMealPoolMock, times(1)).addMeal(mealMock);
    }

    @Test
    void getMeal() {
        MealId mealIdMock = mock(MealId.class);
        Meal expectedMeal = mock(Meal.class);

        when(memoryMealPoolMock.getMeal(mealIdMock)).thenReturn(expectedMeal);

        Meal actualMeal = persistentMealPool.getMeal(mealIdMock);

        assertEquals(expectedMeal, actualMeal);
        verify(memoryMealPoolMock, times(1)).getMeal(mealIdMock);
        verifyNoInteractions(mealStorageMock);
    }

    @Test
    void getAllMeals() {
        Collection<Meal> expectedMeals = List.of(mock(Meal.class), mock(Meal.class));
        when(memoryMealPoolMock.getAllMeals()).thenReturn(expectedMeals);

        Collection<Meal> actualMeals = persistentMealPool.getAllMeals();

        assertEquals(expectedMeals, actualMeals);
        verify(memoryMealPoolMock, times(1)).getAllMeals();
        verifyNoInteractions(mealStorageMock);
    }
}

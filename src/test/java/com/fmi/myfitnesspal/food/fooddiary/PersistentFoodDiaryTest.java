package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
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
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistentFoodDiaryTest {

    @Mock
    private FoodDiary memoryFoodDiaryMock;

    @Mock
    private DataStorage<FoodDiary> consumedFoodStorageMock;

    private Path testFilePath;
    private PersistentFoodDiary persistentFoodDiary;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testFilePath = Path.of("dummy_diary.json");
        testDate = LocalDate.of(2024, 5, 10);
        persistentFoodDiary = new PersistentFoodDiary(memoryFoodDiaryMock, consumedFoodStorageMock, testFilePath);
    }

    @Test
    void addFoodShouldTriggerSave() throws IOException {
        Food foodMock = mock(Food.class);

        persistentFoodDiary.addFood(testDate, EatingTime.BREAKFAST, foodMock, 100.0);

        verify(memoryFoodDiaryMock, times(1))
                .addFood(testDate, EatingTime.BREAKFAST, foodMock, 100.0);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void addFoodWithIOExceptionShouldNotThrow() throws IOException {
        Food foodMock = mock(Food.class);

        doThrow(new IOException("Simulated disk error"))
                .when(consumedFoodStorageMock).save(memoryFoodDiaryMock, testFilePath);

        assertDoesNotThrow(() -> persistentFoodDiary
                .addFood(testDate, EatingTime.BREAKFAST, foodMock, 100.0));
        verify(memoryFoodDiaryMock, times(1))
                .addFood(testDate, EatingTime.BREAKFAST, foodMock, 100.0);
    }

    @Test
    void removeFoodShouldTriggerSave() throws IOException {
        FoodId foodIdMock = mock(FoodId.class);

        persistentFoodDiary.removeFood(testDate, EatingTime.LUNCH, foodIdMock);

        verify(memoryFoodDiaryMock, times(1))
                .removeFood(testDate, EatingTime.LUNCH, foodIdMock);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void addMealShouldTriggerSave() throws IOException {
        Meal mealMock = mock(Meal.class);

        persistentFoodDiary.addMeal(testDate, EatingTime.DINNER, mealMock);

        verify(memoryFoodDiaryMock, times(1))
                .addMeal(testDate, EatingTime.DINNER, mealMock);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void removeMealShouldTriggerSave() throws IOException {
        MealId mealIdMock = mock(MealId.class);

        persistentFoodDiary.removeMeal(testDate, EatingTime.SNACKS, mealIdMock);

        verify(memoryFoodDiaryMock, times(1))
                .removeMeal(testDate, EatingTime.SNACKS, mealIdMock);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void getDailyCaloriesByDate() {
        when(memoryFoodDiaryMock.getDailyCaloriesByDate(testDate)).thenReturn(1500.0);

        double actualCalories = persistentFoodDiary.getDailyCaloriesByDate(testDate);

        assertEquals(1500.0, actualCalories);
        verify(memoryFoodDiaryMock, times(1)).getDailyCaloriesByDate(testDate);
    }
}

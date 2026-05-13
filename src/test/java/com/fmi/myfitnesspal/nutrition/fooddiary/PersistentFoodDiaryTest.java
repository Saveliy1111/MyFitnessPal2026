package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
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

        persistentFoodDiary.addNutritionElement(testDate, EatingTime.BREAKFAST, foodMock, 100.0);

        verify(memoryFoodDiaryMock, times(1))
                .addNutritionElement(testDate, EatingTime.BREAKFAST, foodMock, 100.0);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void addFoodWithIOExceptionShouldNotThrow() throws IOException {
        Food foodMock = mock(Food.class);

        doThrow(new IOException("Simulated disk error"))
                .when(consumedFoodStorageMock).save(memoryFoodDiaryMock, testFilePath);

        assertDoesNotThrow(() -> persistentFoodDiary
                .addNutritionElement(testDate, EatingTime.BREAKFAST, foodMock, 100.0));

        verify(memoryFoodDiaryMock, times(1))
                .addNutritionElement(testDate, EatingTime.BREAKFAST, foodMock, 100.0);
    }

    @Test
    void removeFoodShouldTriggerSave() throws IOException {
        FoodId foodIdMock = mock(FoodId.class);

        persistentFoodDiary.removeNutritionElement(testDate, EatingTime.LUNCH, foodIdMock);

        verify(memoryFoodDiaryMock, times(1))
                .removeNutritionElement(testDate, EatingTime.LUNCH, foodIdMock);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void addMealShouldTriggerSave() throws IOException {
        Meal mealMock = mock(Meal.class);

        persistentFoodDiary.addNutritionElement(testDate, EatingTime.DINNER, mealMock, 1.0);

        verify(memoryFoodDiaryMock, times(1))
                .addNutritionElement(testDate, EatingTime.DINNER, mealMock, 1.0);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void removeMealShouldTriggerSave() throws IOException {
        MealId mealIdMock = mock(MealId.class);

        persistentFoodDiary.removeNutritionElement(testDate, EatingTime.SNACKS, mealIdMock);

        verify(memoryFoodDiaryMock, times(1))
                .removeNutritionElement(testDate, EatingTime.SNACKS, mealIdMock);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void addRecipeShouldTriggerSave() throws IOException {
        Recipe recipeMock = mock(Recipe.class);

        persistentFoodDiary.addNutritionElement(testDate, EatingTime.DINNER, recipeMock, 1.0);

        verify(memoryFoodDiaryMock, times(1))
                .addNutritionElement(testDate, EatingTime.DINNER, recipeMock, 1.0);
        verify(consumedFoodStorageMock, times(1))
                .save(memoryFoodDiaryMock, testFilePath);
    }

    @Test
    void removeRecipeShouldTriggerSave() throws IOException {
        RecipeId recipeIdMock = mock(RecipeId.class);

        persistentFoodDiary.removeNutritionElement(testDate, EatingTime.SNACKS, recipeIdMock);

        verify(memoryFoodDiaryMock, times(1))
                .removeNutritionElement(testDate, EatingTime.SNACKS, recipeIdMock);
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

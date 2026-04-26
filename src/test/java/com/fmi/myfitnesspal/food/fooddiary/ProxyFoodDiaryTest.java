package com.fmi.myfitnesspal.food.fooddiary;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;
import com.fmi.myfitnesspal.food.MealId;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProxyFoodDiaryTest {

    @Mock
    private UserResourceContainerManager<FoodDiary> foodDiaryManagerMock;

    @Mock
    private FoodDiary activeFoodDiaryMock;

    private ProxyFoodDiary proxyFoodDiary;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.of(2024, 5, 10);
        proxyFoodDiary = new ProxyFoodDiary(foodDiaryManagerMock);
        when(foodDiaryManagerMock.getActiveResourceContainer()).thenReturn(activeFoodDiaryMock);
    }

    @Test
    void addFoodDelegatesToActiveContainer() {
        Food foodMock = mock(Food.class);

        proxyFoodDiary.addFood(testDate, EatingTime.BREAKFAST, foodMock, 150.0);

        verify(activeFoodDiaryMock, times(1))
                .addFood(testDate, EatingTime.BREAKFAST, foodMock, 150.0);
    }

    @Test
    void removeFoodDelegatesToActiveContainer() {
        FoodId foodIdMock = mock(FoodId.class);

        proxyFoodDiary.removeFood(testDate, EatingTime.LUNCH, foodIdMock);

        verify(activeFoodDiaryMock, times(1))
                .removeFood(testDate, EatingTime.LUNCH, foodIdMock);
    }

    @Test
    void addMealDelegatesToActiveContainer() {
        Meal mealMock = mock(Meal.class);

        proxyFoodDiary.addMeal(testDate, EatingTime.DINNER, mealMock);

        verify(activeFoodDiaryMock, times(1)).addMeal(testDate, EatingTime.DINNER, mealMock);
    }

    @Test
    void removeMealDelegatesToActiveContainer() {
        MealId mealIdMock = mock(MealId.class);

        proxyFoodDiary.removeMeal(testDate, EatingTime.SNACKS, mealIdMock);

        verify(activeFoodDiaryMock, times(1))
                .removeMeal(testDate, EatingTime.SNACKS, mealIdMock);
    }

    @Test
    void getFoodsByDateAndEatingTimeDelegatesAndReturnsCorrectly() {
        List<Food> expectedFoods = List.of(mock(Food.class));
        when(activeFoodDiaryMock.getFoodsByDateAndEatingTime(testDate, EatingTime.BREAKFAST)).thenReturn(expectedFoods);

        List<Food> actualFoods = proxyFoodDiary.getFoodsByDateAndEatingTime(testDate, EatingTime.BREAKFAST);

        assertEquals(expectedFoods, actualFoods);
        verify(activeFoodDiaryMock, times(1))
                .getFoodsByDateAndEatingTime(testDate, EatingTime.BREAKFAST);
    }

    @Test
    void getMealsByDateAndEatingTimeDelegatesAndReturnsCorrectly() {
        List<Meal> expectedMeals = List.of(mock(Meal.class));
        when(activeFoodDiaryMock.getMealsByDateAndEatingTime(testDate, EatingTime.DINNER)).thenReturn(expectedMeals);

        List<Meal> actualMeals = proxyFoodDiary.getMealsByDateAndEatingTime(testDate, EatingTime.DINNER);

        assertEquals(expectedMeals, actualMeals);
        verify(activeFoodDiaryMock, times(1))
                .getMealsByDateAndEatingTime(testDate, EatingTime.DINNER);
    }

    @Test
    void getDailyCaloriesByDateDelegatesAndReturnsCorrectly() {
        when(activeFoodDiaryMock.getDailyCaloriesByDate(testDate)).thenReturn(2500.0);

        double actualCalories = proxyFoodDiary.getDailyCaloriesByDate(testDate);

        assertEquals(2500.0, actualCalories);
        verify(activeFoodDiaryMock, times(1)).getDailyCaloriesByDate(testDate);
    }

    @Test
    void getDailyProteinByDateDelegatesAndReturnsCorrectly() {
        when(activeFoodDiaryMock.getDailyProteinByDate(testDate)).thenReturn(150.0);

        double actualProtein = proxyFoodDiary.getDailyProteinByDate(testDate);

        assertEquals(150.0, actualProtein);
        verify(activeFoodDiaryMock, times(1)).getDailyProteinByDate(testDate);
    }

    @Test
    void getDailyCarbsByDateDelegatesAndReturnsCorrectly() {
        when(activeFoodDiaryMock.getDailyCarbsByDate(testDate)).thenReturn(200.0);

        double actualCarbs = proxyFoodDiary.getDailyCarbsByDate(testDate);

        assertEquals(200.0, actualCarbs);
        verify(activeFoodDiaryMock, times(1)).getDailyCarbsByDate(testDate);
    }

    @Test
    void getDailyFatsByDateDelegatesAndReturnsCorrectly() {
        when(activeFoodDiaryMock.getDailyFatsByDate(testDate)).thenReturn(80.0);

        double actualFats = proxyFoodDiary.getDailyFatsByDate(testDate);

        assertEquals(80.0, actualFats);
        verify(activeFoodDiaryMock, times(1)).getDailyFatsByDate(testDate);
    }

    @Test
    void getWeeklyCaloriesBreakdownByDateDelegatesAndReturnsCorrectly() {
        Map<LocalDate, Double> expectedBreakdown = Map.of(testDate, 2000.0);
        when(activeFoodDiaryMock.getWeeklyCaloriesBreakdownByDate(testDate)).thenReturn(expectedBreakdown);

        Map<LocalDate, Double> actualBreakdown = proxyFoodDiary.getWeeklyCaloriesBreakdownByDate(testDate);

        assertEquals(expectedBreakdown, actualBreakdown);
        verify(activeFoodDiaryMock, times(1)).getWeeklyCaloriesBreakdownByDate(testDate);
    }

    @Test
    void getDailyCaloriesByDateAndEatingTimeDelegatesAndReturnsCorrectly() {
        when(activeFoodDiaryMock.getDailyCaloriesByDateAndEatingTime(testDate, EatingTime.LUNCH)).thenReturn(800.0);

        double actualCalories = proxyFoodDiary.getDailyCaloriesByDateAndEatingTime(testDate, EatingTime.LUNCH);

        assertEquals(800.0, actualCalories);
        verify(activeFoodDiaryMock, times(1))
                .getDailyCaloriesByDateAndEatingTime(testDate, EatingTime.LUNCH);
    }

    @Test
    void getAllConsumedFoodsDelegatesAndReturnsCorrectly() {
        List<FoodEntry> expectedEntries = List.of(mock(FoodEntry.class));
        when(activeFoodDiaryMock.getAllConsumedFoods()).thenReturn(expectedEntries);

        List<FoodEntry> actualEntries = proxyFoodDiary.getAllConsumedFoods();

        assertEquals(expectedEntries, actualEntries);
        verify(activeFoodDiaryMock, times(1)).getAllConsumedFoods();
    }

    @Test
    void getAllConsumedMealsDelegatesAndReturnsCorrectly() {
        List<MealEntry> expectedEntries = List.of(mock(MealEntry.class));
        when(activeFoodDiaryMock.getAllConsumedMeals()).thenReturn(expectedEntries);

        List<MealEntry> actualEntries = proxyFoodDiary.getAllConsumedMeals();

        assertEquals(expectedEntries, actualEntries);
        verify(activeFoodDiaryMock, times(1)).getAllConsumedMeals();
    }
}

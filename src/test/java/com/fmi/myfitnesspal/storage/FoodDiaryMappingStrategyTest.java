package com.fmi.myfitnesspal.storage;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodId;
import com.fmi.myfitnesspal.food.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.food.fooddiary.InMemoryFoodDiary;
import org.external.storage.dataholder.food.ConsumedFoodJsonFormat;
import org.external.storage.dataholder.food.FoodDiaryJsonFormat;
import org.external.storage.dataholder.food.FoodJsonFormat;
import org.external.storage.strategy.FoodDiaryMappingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class FoodDiaryMappingStrategyTest {

    private FoodDiaryMappingStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new FoodDiaryMappingStrategy();
    }

    @Test
    void testExtractJsonData() {
        FoodDiary diary = new InMemoryFoodDiary();
        Food apple = Food.builder(new FoodId("Fruit", "Apple"), 100.0, 52.0).build();
        LocalDate testDate = LocalDate.of(2026, 5, 25);
        diary.addFood(testDate, EatingTime.BREAKFAST, apple, 1.0);

        FoodDiaryJsonFormat resultJsonData = strategy.extractJsonData(diary);

        assertEquals(1, resultJsonData.foods().size());
        assertEquals(0, resultJsonData.meals().size());

        ConsumedFoodJsonFormat mappedConsumedFood = resultJsonData.foods().get(0);
        assertEquals("2026-05-25", mappedConsumedFood.date());
        assertEquals("BREAKFAST", mappedConsumedFood.eatingTime());
        assertEquals("Apple", mappedConsumedFood.food().description());
    }

    @Test
    void testFillDomain() {
        FoodDiary emptyDiary = new InMemoryFoodDiary();
        FoodJsonFormat jsonApple = new FoodJsonFormat("Fruit", "Apple", 100.0, 52.0, 14.0, 0.2, 0.3);
        ConsumedFoodJsonFormat consumedFood = new ConsumedFoodJsonFormat("2026-05-25", "BREAKFAST", jsonApple);
        FoodDiaryJsonFormat foodDiaryJsonData = new FoodDiaryJsonFormat(List.of(consumedFood), new ArrayList<>());

        strategy.fillDomain(emptyDiary, foodDiaryJsonData);

        LocalDate expectedDate = LocalDate.of(2026, 5, 25);
        List<Food> loadedFoods = emptyDiary.getFoodsByDateAndEatingTime(expectedDate, EatingTime.BREAKFAST);

        assertEquals(1, loadedFoods.size());
        assertEquals("Apple", loadedFoods.get(0).getId().description());
    }
}

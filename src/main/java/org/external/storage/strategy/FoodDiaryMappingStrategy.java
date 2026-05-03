package org.external.storage.strategy;

import com.fmi.myfitnesspal.food.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.food.FoodEntry;
import com.fmi.myfitnesspal.food.MealEntry;
import org.external.storage.dataholder.food.FoodDiaryJsonFormat;

public final class FoodDiaryMappingStrategy
        implements StorageMappingStrategy<FoodDiary, FoodDiaryJsonFormat> {

    @Override
    public FoodDiaryJsonFormat extractJsonData(FoodDiary foodDiary) {
        return FoodDiaryJsonFormat.toJson(foodDiary);
    }

    @Override
    public void fillDomain(FoodDiary foodDiary, FoodDiaryJsonFormat jsonData) {
        if (jsonData == null) {
            return;
        }

        for (FoodEntry foodEntry : jsonData.toDomainFoods()) {
            foodDiary.addFood(foodEntry.loggedDate(), foodEntry.eatingTime(), foodEntry.food(), 1.0);
        }

        for (MealEntry mealEntry : jsonData.toDomainMeals()) {
            foodDiary.addMeal(mealEntry.loggedDate(), mealEntry.eatingTime(), mealEntry.meal());
        }
    }
}

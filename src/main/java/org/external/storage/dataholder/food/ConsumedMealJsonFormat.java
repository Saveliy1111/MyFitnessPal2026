package org.external.storage.dataholder.food;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Meal;
import com.fmi.myfitnesspal.food.MealEntry;

import java.time.LocalDate;

public record ConsumedMealJsonFormat(
        String date,
        String eatingTime,
        MealJsonFormat meal
) {
    public static ConsumedMealJsonFormat toJson(MealEntry mealEntry) {
        return new ConsumedMealJsonFormat(
                mealEntry.loggedDate().toString(),
                mealEntry.eatingTime().toString(),
                MealJsonFormat.toJson(mealEntry.meal())
        );
    }

    public MealEntry toDomain() {
        LocalDate parsedDate = LocalDate.parse(this.date);
        EatingTime parsedEatingTime = EatingTime.valueOf(this.eatingTime);
        Meal mealInDomainFormat = this.meal.toDomain();

        return new MealEntry(parsedDate, parsedEatingTime, mealInDomainFormat);
    }
}

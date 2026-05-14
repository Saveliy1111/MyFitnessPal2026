package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodEntry;

import java.time.LocalDate;

public record ConsumedFoodJsonFormat(
        String date,
        String eatingTime,
        FoodJsonFormat food
) {
    public static ConsumedFoodJsonFormat toJson(FoodEntry foodEntry) {
        return new ConsumedFoodJsonFormat(
                foodEntry.loggedDate().toString(),
                foodEntry.eatingTime().toString(),
                FoodJsonFormat.toJson(foodEntry.food())
                );
    }

    public FoodEntry toDomain() {
        LocalDate parsedDate = LocalDate.parse(this.date);
        EatingTime parsedEatingTime = EatingTime.valueOf(this.eatingTime);
        Food foodInDomainFormat = this.food.toDomain();

        return new FoodEntry(parsedDate, parsedEatingTime, foodInDomainFormat);
    }

}

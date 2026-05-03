package org.external.storage.dataholder.food;

import com.fmi.myfitnesspal.food.EatingTime;
import com.fmi.myfitnesspal.food.Food;
import com.fmi.myfitnesspal.food.FoodEntry;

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

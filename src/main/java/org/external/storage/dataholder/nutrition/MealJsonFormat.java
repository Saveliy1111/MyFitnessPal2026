package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;

import java.util.ArrayList;
import java.util.List;

public record MealJsonFormat(
        String name,
        String description,
        List<FoodJsonFormat> foods
) {

    public Meal toDomain() {
        MealId mealId = new MealId(this.name, this.description);
        Meal meal = new Meal(mealId);

        for (FoodJsonFormat jsonFood : this.foods) {
            Food food = jsonFood.toDomain();

            meal.addFood(food, 1.0);
        }

        return meal;
    }

    public static MealJsonFormat toJson(Meal meal) {
        List<FoodJsonFormat> jsonFoodsInMeal = new ArrayList<>();

        for (Food food : meal.getFoods()) {
            jsonFoodsInMeal.add(FoodJsonFormat.toJson(food));
        }

        return new MealJsonFormat(
                meal.getId().name(),
                meal.getId().description(),
                jsonFoodsInMeal
        );
    }
}

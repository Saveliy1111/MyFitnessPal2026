package org.external.storage.dataholder.nutrition;

import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;

import java.util.Optional;

public record FoodJsonFormat(
        String brand,
        String description,
        double servingSize,
        double calories,
        Double carbs,
        Double fats,
        Double protein
) {
    public Food toDomain() {
        FoodId id = new FoodId(this.brand, this.description);
        Food.FoodBuilder builder = Food.builder(id, this.servingSize, this.calories);

        if (this.carbs != null) {
            builder.setCarbs(Optional.of(this.carbs));
        }
        if (this.fats != null) {
            builder.setFats(Optional.of(this.fats));
        }
        if (this.protein != null) {
            builder.setProtein(Optional.of(this.protein));
        }

        return builder.build();
    }

    public static FoodJsonFormat toJson(Food food) {
        return new FoodJsonFormat(
                food.getId().brand(),
                food.getId().description(),
                food.getServingSize(),
                food.getCalories(),
                food.getCarbs().orElse(null),
                food.getFats().orElse(null),
                food.getProtein().orElse(null)
        );
    }
}

package com.fmi.myfitnesspal.nutrition.food;

import java.util.Optional;

import static com.fmi.myfitnesspal.utility.validator.Validator.requireNonNegative;
import static com.fmi.myfitnesspal.utility.validator.Validator.requireNotNull;

public final class FoodCalculator {

    private FoodCalculator() {
    }

    public static Food recalculateFoodParameters(Food originalFood, double servingsCount) {
        requireNotNull(originalFood, "food cannot be null");
        requireNonNegative(servingsCount, "servingsCount cannot be negative");


        double newCalories = originalFood.getCalories() * servingsCount;
        Optional<Double> newFats = originalFood.getFats().map(fats -> fats * servingsCount);
        Optional<Double> newProtein = originalFood.getProtein().map(protein -> protein * servingsCount);
        Optional<Double> newCarbs = originalFood.getCarbs().map(carbs -> carbs * servingsCount);
        double newServingsSize = originalFood.getServingSize() * servingsCount;

        return Food.builder(originalFood.getId(), newServingsSize, newCalories)
                .setFats(newFats)
                .setProtein(newProtein)
                .setCarbs(newCarbs)
                .build();
    }
}

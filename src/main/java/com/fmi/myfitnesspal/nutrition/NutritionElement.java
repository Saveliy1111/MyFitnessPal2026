package com.fmi.myfitnesspal.nutrition;

import java.util.Optional;

/**
 * Represents a unified nutritional element in the application.
 * This can be a single Food, a combined Meal, or a calculated Recipe.
 * Implements the Component role in the Composite Design Pattern.
 */
public interface NutritionElement {

    String getName();

    double getCalories();

    Optional<Double> getProtein();

    Optional<Double> getCarbs();

    Optional<Double> getFats();

    NutritionElement recalculateParametersFor(double servingSize);
}

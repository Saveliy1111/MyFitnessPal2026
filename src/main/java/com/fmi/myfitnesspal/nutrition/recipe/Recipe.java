package com.fmi.myfitnesspal.nutrition.recipe;

import com.fmi.myfitnesspal.nutrition.NutritionElement;
import com.fmi.myfitnesspal.nutrition.food.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static com.fmi.myfitnesspal.utility.validator.Validator.requireNonNegative;

public final class Recipe implements NutritionElement {

    private final RecipeId id;
    private final List<Food> ingredients;
    private final double totalServings;

    public Recipe(RecipeId id, double totalServings) {
        requireNonNegative(totalServings, "Total Servings cannot be negative");
        this.id = id;
        this.totalServings = totalServings;
        this.ingredients = new ArrayList<>();
    }

    public RecipeId getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return this.id.name();
    }

    public double getTotalServings() {
        return this.totalServings;
    }

    public void addIngredient(Food food, double numberOfServings) {
        Food adjustedIngredient = food.recalculateParametersFor(numberOfServings);
        this.ingredients.add(adjustedIngredient);
    }

    public List<Food> getIngredients() {
        return Collections.unmodifiableList(this.ingredients);
    }

    @Override
    public double getCalories() {
        double total = 0;
        for (Food food : this.ingredients) {
            total += food.getCalories();
        }
        return total;
    }

    @Override
    public Optional<Double> getProtein() {
        return getMacronutrient(Food::getProtein);
    }

    @Override
    public Optional<Double> getCarbs() {
        return getMacronutrient(Food::getCarbs);
    }

    @Override
    public Optional<Double> getFats() {
        return getMacronutrient(Food::getFats);
    }

    private Optional<Double> getMacronutrient(Function<Food, Optional<Double>> macroExtractor) {
        double totalMacro = 0.0;
        boolean hasAtLeastOneKnownValue = false;

        for (Food food : this.ingredients) {
            Optional<Double> macro = macroExtractor.apply(food);

            if (macro.isPresent()) {
                totalMacro += macro.get();
                hasAtLeastOneKnownValue = true;
            }
        }

        if (hasAtLeastOneKnownValue) {
            return Optional.of(totalMacro);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Recipe recalculateParametersFor(double servingSize) {
        requireNonNegative(servingSize, "serving size cannot be negative");

        double ratio = servingSize / this.totalServings;
        Recipe recalculatedRecipe = new Recipe(this.id, servingSize);
        for (Food ingredient : this.ingredients) {
            recalculatedRecipe.addIngredient(ingredient, ratio);
        }

        return recalculatedRecipe;
    }

    @Override
    public String toString() {
        return String.format("Recipe: %s (Total servings: %.1f, Total calories: %.1f)",
                getName(), totalServings, getCalories());
    }
}

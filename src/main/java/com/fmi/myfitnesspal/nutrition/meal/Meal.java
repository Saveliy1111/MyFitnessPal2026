package com.fmi.myfitnesspal.nutrition.meal;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.NutritionElement;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static com.fmi.myfitnesspal.utility.validator.Validator.requireNonNegative;

public final class Meal implements NutritionElement {

    private final MealId id;
    private final List<Food> foods;

    public Meal(MealId id) {
        this.id = id;
        this.foods = new ArrayList<>();
    }

    public MealId getId() {
        return this.id;
    }

    public List<Food> getFoods() {
        return Collections.unmodifiableList(this.foods);
    }

    public void addFood(Food food, double numberOfServings) {
        Food modifiedFood = food.recalculateParametersFor(numberOfServings);
        this.foods.add(modifiedFood);
    }

    public void removeFood(FoodId targetId) {
        if (isMissing(targetId)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_FOOD_IN_MEAL_MESSAGE);
        }

        this.foods.removeIf(food -> food.getId().equals(targetId));
    }

    @Override
    public String getName() {
        return this.id.name() + " " + this.id.description();
    }

    @Override
    public double getCalories() {
        double calories = 0;
        for (Food food : this.foods) {
            calories += food.getCalories();
        }
        return calories;
    }

    @Override
    public Optional<Double> getProtein() {
        return Optional.of(getMacroNutrient(Food::getProtein));
    }

    @Override
    public Optional<Double> getCarbs() {
        return Optional.of(getMacroNutrient(Food::getCarbs));
    }

    @Override
    public Optional<Double> getFats() {
        return Optional.of(getMacroNutrient(Food::getFats));
    }

    private double getMacroNutrient(Function<Food, Optional<Double>> macroExtractor) {
        double totalMacro = 0.0;
        for (Food food : this.foods) {
            totalMacro += macroExtractor.apply(food).orElse(0.0);
        }
        return totalMacro;
    }

    @Override
    public Meal recalculateParametersFor(double servingSize) {
        requireNonNegative(servingSize, "serving size cannot be negative");

        Meal recalculatedMeal = new Meal(this.id);
        for (Food food : this.foods) {
            recalculatedMeal.addFood(food, servingSize);
        }

        return recalculatedMeal;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Meal consists of:");
        sb.append(System.lineSeparator());
        for (Food food : this.foods) {
            sb.append("   ");
            sb.append(food.toString());
            sb.append(System.lineSeparator());
        }

        return sb.toString();
    }

    private boolean isMissing(FoodId targetId) {
        return this.foods.stream().noneMatch(food -> food.getId().equals(targetId));
    }
}

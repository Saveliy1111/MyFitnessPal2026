package com.fmi.myfitnesspal.nutrition.fooddiary;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.NutritionElement;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodCalculator;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipe.RecipePortionCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static com.fmi.myfitnesspal.utility.validator.Validator.requireNotNull;

public final class DailyFoodDiary {

    private final Map<EatingTime, List<NutritionElement>> consumedElements;

    public DailyFoodDiary() {
        this.consumedElements = new HashMap<>();

        for (EatingTime eatingTime : EatingTime.values()) {
            this.consumedElements.put(eatingTime, new ArrayList<>());
        }
    }

    public void addNutritionElement(EatingTime eatingTime, NutritionElement element, double servings) {
        requireNotNull(eatingTime, "Eating time cannot be null");
        requireNotNull(element, "Element cannot be null");

        NutritionElement portionedElement;
        if (element instanceof Food) {
            portionedElement = FoodCalculator.recalculateFoodParameters((Food) element, servings);
        } else if (element instanceof Recipe) {
            portionedElement = RecipePortionCalculator.calculatePortion((Recipe) element, servings);
        } else {
            portionedElement = element;
        }

        this.consumedElements.get(eatingTime).add(portionedElement);
    }

    public void addNutritionElement(EatingTime eatingTime, NutritionElement element) {
        requireNotNull(eatingTime, "Eating time cannot be null");
        requireNotNull(element, "Element cannot be null");
        this.consumedElements.get(eatingTime).add(element);
    }

    public void removeNutritionElement(EatingTime eatingTime, FoodId id) {
        if (foodIsMissing(eatingTime, id)) {
            throw new IllegalArgumentException(GlobalConstants.FOOD_NOT_CONSUMED_MESSAGE);
        }

        this.consumedElements.get(eatingTime).removeIf(element ->
                element instanceof Food && ((Food) element).getId().equals(id));
    }

    public void removeNutritionElement(EatingTime eatingTime, MealId id) {
        requireNotNull(eatingTime, "Eating time cannot be null");
        requireNotNull(id, "Id cannot be null");

        if (mealIsMissing(eatingTime, id)) {
            throw new IllegalArgumentException(GlobalConstants.MEAL_NOT_CONSUMED_MESSAGE);
        }

        this.consumedElements.get(eatingTime).removeIf(element ->
                element instanceof Meal && ((Meal) element).getId().equals(id));
    }

    public void removeNutritionElement(EatingTime eatingTime, RecipeId id) {
        requireNotNull(eatingTime, "Eating time cannot be null");
        requireNotNull(id, "Id cannot be null");

        if (recipeIsMissing(eatingTime, id)) {
            throw new IllegalArgumentException(GlobalConstants.RECIPE_SERVING_NOT_CONSUMED_MESSAGE);
        }

        this.consumedElements.get(eatingTime).removeIf(element ->
                element instanceof Recipe && ((Recipe) element).getId().equals(id));
    }

    public List<Food> getFoodsByEatingTime(EatingTime eatingTime) {
        requireNotNull(eatingTime, "Eating time cannot be null");

        List<Food> foods = new ArrayList<>();
        for (NutritionElement element : this.consumedElements.get(eatingTime)) {
            if (element instanceof Food) {
                foods.add((Food) element);
            }
        }
        return Collections.unmodifiableList(foods);
    }

    public List<Meal> getMealsByEatingTime(EatingTime eatingTime) {
        requireNotNull(eatingTime, "Eating time cannot be null");

        List<Meal> meals = new ArrayList<>();
        for (NutritionElement element : this.consumedElements.get(eatingTime)) {
            if (element instanceof Meal) {
                meals.add((Meal) element);
            }
        }
        return Collections.unmodifiableList(meals);
    }

    public List<Recipe> getRecipesByEatingTime(EatingTime eatingTime) {
        requireNotNull(eatingTime, "Eating time cannot be null");

        List<Recipe> recipes = new ArrayList<>();
        for (NutritionElement element : this.consumedElements.get(eatingTime)) {
            if (element instanceof Recipe) {
                recipes.add((Recipe) element);
            }
        }
        return Collections.unmodifiableList(recipes);
    }

    public double getDailyCalories() {
        double dailyCalories = 0;
        for (EatingTime eatingTime : EatingTime.values()) {
            dailyCalories += getDailyCaloriesByEatingTime(eatingTime);
        }
        return dailyCalories;
    }

    public double getDailyCaloriesByEatingTime(EatingTime eatingTime) {
        requireNotNull(eatingTime, "Eating time cannot be null");

        double dailyCalories = 0;
        for (NutritionElement element : this.consumedElements.get(eatingTime)) {
            dailyCalories += element.getCalories();
        }
        return dailyCalories;
    }

    public double getDailyProtein() {
        return getDailyMacroNutrient(NutritionElement::getProtein);
    }

    public double getDailyCarbs() {
        return getDailyMacroNutrient(NutritionElement::getCarbs);
    }

    public double getDailyFats() {
        return getDailyMacroNutrient(NutritionElement::getFats);
    }

    private double getDailyMacroNutrient(Function<NutritionElement, Optional<Double>> macroExtractor) {
        double dailyMacroNutrient = 0;
        for (EatingTime eatingTime : EatingTime.values()) {
            for (NutritionElement element : this.consumedElements.get(eatingTime)) {
                dailyMacroNutrient += macroExtractor.apply(element).orElse(0.0);
            }
        }
        return dailyMacroNutrient;
    }

    private boolean foodIsMissing(EatingTime eatingTime, FoodId id) {
        return this.consumedElements.get(eatingTime).stream()
                .noneMatch(element -> element instanceof Food && ((Food) element).getId().equals(id));
    }

    private boolean mealIsMissing(EatingTime eatingTime, MealId id) {
        return this.consumedElements.get(eatingTime).stream()
                .noneMatch(element -> element instanceof Meal && ((Meal) element).getId().equals(id));
    }

    private boolean recipeIsMissing(EatingTime eatingTime, RecipeId id) {
        return this.consumedElements.get(eatingTime).stream()
                .noneMatch(element -> element instanceof Recipe && ((Recipe) element).getId().equals(id));
    }

}

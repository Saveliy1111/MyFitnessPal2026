package com.fmi.myfitnesspal.command.nutrition.meal;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.parser.IngredientParser;
import com.fmi.myfitnesspal.command.parser.ParsedIngredient;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;


import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.constants.GlobalConstants.ARGUMENTS_PER_INGREDIENT;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MEAL_BASE_ARGUMENTS_COUNT;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MIN_MEAL_ARGUMENTS;

public final class CreateMealCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "create-meal";
    private final MealPool meals;
    private final FoodPool foods;

    public CreateMealCommand(MealPool meals, FoodPool foods) {
        this.meals = meals;
        this.foods = foods;
    }

    /**
     * @param arguments a list of string in the format: mealName MealDescription brand1 description1 servings1 and so on
     */

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArguments(arguments);

        MealId mealId = new MealId(arguments.get(0), arguments.get(1));
        Meal resultMeal = new Meal(mealId);

        List<ParsedIngredient> parsedIngredients = IngredientParser.parse(arguments, MEAL_BASE_ARGUMENTS_COUNT);
        for (ParsedIngredient parsedIngredient : parsedIngredients) {
            FoodId foodId = new FoodId(parsedIngredient.foodBrand(), parsedIngredient.foodDescription());
            double ingredientServings = parsedIngredient.servingSize();

            Food food = this.foods.getFood(foodId);
            resultMeal.addFood(food, ingredientServings);
        }

        this.meals.addMeal(resultMeal);

        return GlobalConstants.SUCCESSFULLY_CREATED_MEAL_MESSAGE;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <mealName> <MealDescription> <brand1> <description1> <servings1> ...";
    }

    private void validateArguments(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, (args) -> args.size() >= MIN_MEAL_ARGUMENTS
                && (args.size() - MEAL_BASE_ARGUMENTS_COUNT) % ARGUMENTS_PER_INGREDIENT == 0
        );
    }
}

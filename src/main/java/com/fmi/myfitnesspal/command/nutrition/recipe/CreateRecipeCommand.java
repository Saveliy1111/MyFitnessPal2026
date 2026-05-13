package com.fmi.myfitnesspal.command.nutrition.recipe;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.parser.IngredientParser;
import com.fmi.myfitnesspal.command.parser.ParsedIngredient;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDouble;
import static com.fmi.myfitnesspal.constants.GlobalConstants.ARGUMENTS_PER_INGREDIENT;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MIN_RECIPE_ARGUMENTS;
import static com.fmi.myfitnesspal.constants.GlobalConstants.RECIPE_BASE_ARGUMENTS_COUNT;

public final class CreateRecipeCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "create-recipe";
    private final RecipePool recipes;
    private final FoodPool foods;

    public CreateRecipeCommand(RecipePool recipes, FoodPool foods) {
        this.recipes = recipes;
        this.foods = foods;
    }

    /**
     * @param arguments a list of string in the format: recipeName totalServings brand1 description1 servings1 and so on
     */
    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArguments(arguments);

        RecipeId recipeId = new RecipeId(arguments.get(0));
        double totalServings = parseDouble(arguments.get(1));
        Recipe resultRecipe = new Recipe(recipeId, totalServings);

        List<ParsedIngredient> parsedIngredients = IngredientParser.parse(arguments, RECIPE_BASE_ARGUMENTS_COUNT);
        for (ParsedIngredient parsedIngredient : parsedIngredients) {
            FoodId foodId = new FoodId(parsedIngredient.foodBrand(), parsedIngredient.foodDescription());
            double ingredientServings = parsedIngredient.servingSize();

            Food food = this.foods.getFood(foodId);
            resultRecipe.addIngredient(food, ingredientServings);
        }

        this.recipes.addRecipe(resultRecipe);

        return GlobalConstants.SUCCESSFULLY_CREATED_RECIPE_MESSAGE;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <recipeName> <totalServings> <brand1> <description1> <servings1> ...";
    }

    private void validateArguments(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, (args) -> args.size() >= MIN_RECIPE_ARGUMENTS
                        && (args.size() - RECIPE_BASE_ARGUMENTS_COUNT) % ARGUMENTS_PER_INGREDIENT == 0
        );
    }
}

package com.fmi.myfitnesspal.command.nutrition.recipe;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;

import java.time.LocalDate;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseEatingTime;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDouble;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class AddRecipeCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "add-recipe";
    private static final int ARGUMENTS_COUNT = 4;
    private final FoodDiary diary;
    private final RecipePool availableRecipes;

    public AddRecipeCommand(FoodDiary diary, RecipePool availableRecipes) {
        this.diary = diary;
        this.availableRecipes = availableRecipes;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        LocalDate date = parseDate(arguments.get(0));
        EatingTime eatingTime = parseEatingTime(arguments.get(1));

        RecipeId recipeId = new RecipeId(arguments.get(2));
        double servingsEaten = parseDouble(arguments.get(3));
        Recipe targetRecipe = this.availableRecipes.getRecipe(recipeId);

        this.diary.addNutritionElement(date, eatingTime, targetRecipe, servingsEaten);

        return GlobalConstants.SUCCESSFULLY_ADDED_RECIPE_MESSAGE;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <date> <eating time> <recipeName> <servingsEaten>";
    }
}

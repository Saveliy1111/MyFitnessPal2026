package com.fmi.myfitnesspal.command.nutrition.recipe;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;

import java.time.LocalDate;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseEatingTime;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class RemoveRecipeCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "remove-recipe";
    private static final int ARGUMENTS_COUNT = 3;
    private final FoodDiary diary;

    public RemoveRecipeCommand(FoodDiary diary) {
        this.diary = diary;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        LocalDate date = parseDate(arguments.get(0));
        EatingTime eatingTime = parseEatingTime(arguments.get(1));
        RecipeId recipeId = new RecipeId(arguments.get(2));

        this.diary.removeNutritionElement(date, eatingTime, recipeId);

        return GlobalConstants.SUCCESSFULLY_REMOVED_RECIPE_MESSAGE;
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <date> <eatingTime> <recipeName>";
    }
}
